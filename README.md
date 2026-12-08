# VAT Manager · 财险增值税管理系统

面向财产保险公司的增值税管理系统（P0 生产形态），覆盖**数据接入、销项、进项、发票、申报、对账、批处理与税局通道适配**。系统按“业、财、税、票、档”一体化思路设计，重点处理财险特有的保费价税分离、免税业务、理赔外购服务进项、费控/收付费两路进项转出，以及交强险之外的车船税边界。

技术栈：Spring Boot 3.5.3 · MyBatis-Plus 3.5.12 · MySQL 8 · JWT · Vue 3 · Element Plus · ECharts。

## 功能范围

| 模块 | 功能 |
|---|---|
| 税务工作台 | 本期销项/进项/转出/应纳税额、待开票保单、待认证进项、异常发票、6 个月趋势、转出来源、进项结构、接口日志 |
| 数据接入 | 核心/收付费/理赔/佣金源事件 staging、模拟接入、事件转换、开票请求、错误重试 |
| 销项管理 | 保单/保费录入、价税分离、蓝票开具、免税发票、退保/批改红冲、销项发票池、税局回执 |
| 进项管理 | 进项发票录入、查验、勾选认证、手续费/维修/救援/公估/房租/IT/广告等类别、异常票识别 |
| 进项转出 | 费控逐票转出、收付费按免税销售额占比转出、手工调整、余额校验、幂等与失败原因留痕 |
| 申报管理 | 主表 + 附表一/二/四 + 减免税明细 + 附加税费，栏次取数、7 项表间勾稽、提交、缴款、完税凭证 |
| 对账中心 | 销项、进项、转出、申报表三方勾稽，分来源展示费控/收付费/手工转出 |
| 批处理中心 | 8 个作业定义、Cron/手动触发、实例与步骤日志、幂等互斥、失败重试 |
| 税局通道 | `TaxBureauGateway` 适配层、Mock 开票/查验/申报/缴款、请求响应报文留痕 |
| 基础配置 | 税率、税码、纳税主体、税政规则、业务映射、税期日历、通道、总分机构汇总 |
| 系统管理 | 用户、角色、菜单/按钮级 RBAC |

## AI-native 开发文档

本项目按 AI-native 开发方式交付：Agent 完成设计、编码、构建、API/UI 验证与提交，人工负责需求、范围和验收。过程文档已落盘：

- [AGENTS.md](AGENTS.md)：后续 AI/人协作入口、命令、约定、生产注意
- [docs/AI_NATIVE.md](docs/AI_NATIVE.md)：AI-native 开发闭环、工具链、人工介入点
- [docs/spec/P0.md](docs/spec/P0.md)：P0 范围、场景、验收标准
- [docs/adr/](docs/adr/)：税局 Mock、staging+批处理、申报模板、规则配置等关键决策
- [docs/tasks/P0.md](docs/tasks/P0.md)：任务清单与 P1 后续
- [docs/verification.md](docs/verification.md)：28 项 API、20 项浏览器巡检、金额勾稽与截图

## 核心业务规则

- **保费价税分离**：含税保费按 `不含税金额 = 保费 ÷ (1 + 税率)` 计算，税额取差额，保留 2 位小数。
- **免税业务**：农险、出口货物保险等以 `exempt_flag` 标识，税额为 0，开具免税发票。
- **红冲**：红字发票金额与税额取负，关联原蓝票；原蓝票状态置为已红冲，保单同步置为已红冲。
- **进项转出两路**：
  - 费控按发票逐票推送，系统校验发票状态、认证状态、剩余可转出余额；
  - 收付费按 `无法划分进项 × 免税销售额 ÷ 全部销售额` 计算，系统重算比例并校验；
  - 两路均支持幂等键，重复推送不会重复入账。
- **申报计算**：
  - `可抵扣进项 = max(0, 进项税额 - 进项转出)`
  - `应纳税额 = max(0, 销项税额 - 可抵扣进项 - 上期留抵)`
  - 附加税费按应纳税额的 12% 演示计算（城建税 7% + 教育费附加 3% + 地方教育附加 2%）。
- **申报状态**：草稿 → 已生成 → 已申报 → 已缴款；申报失败可重新提交。

## 数据接入与批处理

生产环境不直接手工造发票，而是由源系统推送业务事件，系统先落 staging，再由批处理转换：

- 源系统：核心业务（新保单/批改/退保）、收付费（保费实收/退费）、理赔（赔款支付/维修/救援/公估）、佣金（手续费结算）。
- staging 表：`src_event`，保留源系统、事件 ID、业务号、保单号、金额、税额、税期、原始报文、批次号、状态和错误信息。
- 转换规则：
  - `POLICY_NEW/POLICY_ENDORSE` → 生成待开票保单；
  - `PREMIUM_RECEIPT` → 生成 `invoice_request` 开票请求；
  - `CLAIM_PAYMENT/COMMISSION_SETTLEMENT` → 生成待查验进项发票；
  - 转换失败可重置为待转换并重试，重复事件按源系统 + 事件 ID 幂等。
- 开票请求：`invoice_request` 先入队，再由批处理统一开票，支持失败重试。
- 批处理作业：源事件转换、待开票批量开具、进项批量查验、进项批量认证、转出批量校验、申报表生成、对账扫描、数据归档。
- 作业控制台：Cron、启停、手动触发、批次号、实例/步骤状态、读取/成功/失败数量和执行信息；单实例互斥，避免重复触发。

> 演示数据中的 4 条源事件已转换，产生 1 个待开票请求、2 张待查验进项票和 1 张待开票保单。可在“数据接入”页面继续模拟接入和转换。

## 申报表体系

申报表由模板引擎生成，不再只存一个汇总金额：

- 主表：增值税纳税申报表（一般纳税人适用）。
- 附表一：本期销售情况明细，拆分 6% 应税、免税、红字发票和合计。
- 附表二：本期进项税额明细，拆分专票、海关缴款书、其他凭证，以及按原因拆分的进项转出。
- 附表四：税额抵减情况表。
- 增值税减免税申报明细表：农险、出口货物保险、其他免税。
- 附加税费申报表：城建税 7%、教育费附加 3%、地方教育附加 2%。
- 表间勾稽：主表销项/进项/转出/应纳税额、附加税费、应缴合计、附表二转出明细共 7 项校验。
- 模板带版本与生效日期，支持后续按税局表单版本扩展；附表三/五按业务适用性暂未启用。

## 配置与规则

- 税政规则：免税、纳税义务时点、无法划分进项转出、附加税费率，按优先级和生效日期匹配。
- 业务映射：产品→税码/税率、费用类别→进项处理、转出原因→申报表栏次。
- 税期日历：税期起止、申报截止、缴款截止、开放/关账。
- 通道配置：Mock、乐企、电子税务局、服务商模式，以及证书别名和超时。
- 总分机构：总公司汇总、分支机构预缴率和分摊比例。
- 产品税率解析：`GET /api/config/resolve-policy`，前端录入保单时可自动带出税率与免税标识。

## 架构

```mermaid
flowchart LR
  Core[核心业务] --> Src[数据接入 staging]
  Pay[收付费] --> Src
  Claims[理赔] --> Src
  Commission[佣金] --> Src
  Fee[费控] -->|逐票转出| Input[进项管理]
  Src --> Batch[批处理作业]
  Batch --> Output[销项管理]
  Batch --> Input
  Batch --> Req[开票请求]
  Req --> Invoice[发票管理]
  Output --> Invoice
  Input --> Invoice
  Invoice --> Filing[申报管理]
  Input --> Filing
  Filing --> Recon[对账中心]
  Filing --> Gateway[TaxBureauGateway]
  Gateway --> Mock[Mock 税局通道]
  Gateway -.生产替换.-> Real[乐企 / 电子税务局 / 服务商]
```

后端分层：

```text
controller → service → mapper(MyBatis-Plus) → MySQL
BatchScheduler → BatchJobService → 源事件转换/开票/进项/申报/对账
FilingService → ReturnEngineService → 主表与附表
TaxBureauGateway → Mock / 乐企 / 电子税务局 / 服务商
```

## 快速开始

### 环境要求

- JDK 21+
- Node.js 20+
- MySQL 8.x
- Maven 3.9+（也可使用 IntelliJ 内置 Maven）

### 1. 创建数据库

```sql
CREATE DATABASE vat_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置数据库

复制示例配置并填写实际连接信息：

```bash
copy db-config.sample.cmd db-config.cmd
```

`db-config.cmd` 已被 `.gitignore` 排除，不会提交到仓库。

### 3. 启动后端

```bash
start-backend.cmd
```

默认端口 `8083`，启动时会自动执行 `schema.sql` 与 `data.sql`，并初始化演示账号。

### 4. 启动前端

```bash
start-frontend.cmd
```

默认地址：`http://127.0.0.1:5175`，Vite 会代理 `/api` 到 `http://127.0.0.1:8083`。

### 演示账号

| 账号 | 角色 | 密码 |
|---|---|---|
| `admin` | 超级管理员 | `admin123` |
| `taxmanager` | 税务经理 | `admin123` |
| `taxops` | 税务专员 | `admin123` |

### 模拟实际使用流程

1. 进入“数据接入”，点击“模拟接入”，再点击“转换待处理”；
2. 进入“批处理中心”，手动运行 `SOURCE_TRANSFORM`、`INVOICE_ISSUE` 或 `INPUT_VERIFY`；
3. 进入“申报台账”，生成当期申报表，点“详情”查看主表和附表；
4. 进入“对账中心”，查看销项/进项/转出/申报表三方勾稽；
5. 进入“基础配置 → 规则与日历”，查看税政规则、映射、税期日历、通道和总分机构。

## 验证

### API 冒烟

```bash
node scripts/api-smoke.mjs
```

当前覆盖 28 项：登录、工作台、保单/进项/转出查询、新增保单、价税分离、开票、红冲、进项录入/查验/认证、费控推送与幂等、手工转出、收付费比例转出、申报生成、对账、税局状态与日志，以及源事件、批处理作业/执行、税政规则、映射、税期日历、农险税政解析、申报表 6 张表单和 7 项勾稽。

> 冒烟会写入测试保单、发票与转出记录，可用 `scripts/cleanup-smoke.sql` 清理后重新生成当期申报表。

### 浏览器巡检

```bash
node scripts/ui-smoke.mjs
```

使用本机 Chromium/Chrome/Edge 执行登录和 13 个页面巡检，并验证新增保单、收付费推送、配置页签、申报表主表+附表详情、批处理运行确认等交互，共 20 项检查。可通过 `CHROME_PATH` 指定浏览器；截图输出到 `docs/screenshots/`。

### 生产构建

```bash
build-backend.cmd
build-frontend.cmd
```

## 税局对接

当前实现为 **Mock 税局通道**，用于联调开票、查验、申报和缴款：

- 接口：`TaxBureauGateway`
- 实现：`MockTaxBureauGateway`
- 日志：`integration_log`，按通道、动作、请求/响应报文、幂等键留痕

生产接入需要准备：

1. 税局准入/备案、电子税务局账号、乐企接入资格；
2. 税务数字证书、SM2/SM4 密钥、税控设备（如走老模式）；
3. 官方接口文档、测试环境/沙箱、测试纳税人；
4. 专线/VPN/IP 白名单与数据合规授权；
5. 用乐企、电子税务局或服务商适配器替换 `MockTaxBureauGateway`，业务层无需改动。

> 本项目不包含真实税局证书、准入资质和各省差异化报文，不能直接用于生产申报。

## 项目结构

```text
vat-management/
├─ backend/                 Spring Boot 后端
│  ├─ src/main/java/com/vat/
│  │  ├─ source/            源事件接入、转换、开票请求
│  │  ├─ batch/             批处理作业、调度、实例日志
│  │  ├─ output/            销项与保单
│  │  ├─ input/             进项、转出、集成日志
│  │  ├─ filing/            申报、模板引擎、对账
│  │  ├─ taxbureau/         税局网关与 Mock 实现
│  │  ├─ master/            税率、税码、主体、规则、映射、日历、通道
│  │  ├─ dashboard/         工作台
│  │  └─ system/            认证、用户、角色
│  └─ src/main/resources/db/ schema.sql / data.sql
├─ frontend/                Vue 3 前端
│  └─ src/views/            登录、工作台、数据接入、批处理、销项、进项、申报、对账、通道、配置
├─ scripts/
│  ├─ api-smoke.mjs         API 冒烟
│  ├─ ui-smoke.mjs          浏览器巡检
│  └─ cleanup-smoke.sql     冒烟数据清理
└─ docs/screenshots/        页面截图
```

## 已知边界

- 税局通道为 Mock，不含真实证书、乐企准入、OFD/XML 版式文件与红字确认单交互细节。
- 申报表已实现主表 + 附表一/二/四 + 减免税明细 + 附加税费，附表三/五按业务适用性暂未启用；不是税局官方校验器，生产需按最新公告和省份差异调整模板。
- 源系统接入为模拟事件/转换，真实核心、收付费、理赔、佣金接口需要接口文档、测试环境和授权后再替换 adapter。
- 批处理为单机调度，未接分布式锁/XXL-Job；作业默认停用，避免演示数据被自动处理。
- 未实现批量导入/导出、发票 OCR、影像附件与电子会计档案。
- RBAC 为菜单/按钮级，数据权限为演示级；未实现审批流、职责分离和完整审计。
- 集成接口使用 `X-Integration-Key` 演示鉴权，生产应改为双向证书、签名验签与 IP 白名单。
- 附加税费按 12% 固定比例演示，生产需按地区、税种与减免政策配置。
- 演示数据中的税号、发票号、税局回执均为虚构。

## 截图

| 登录 | 工作台 |
|---|---|
| ![登录](docs/screenshots/login.png) | ![工作台](docs/screenshots/dashboard.png) |

| 保单与开票 | 进项转出 |
|---|---|
| ![保单](docs/screenshots/policies.png) | ![转出](docs/screenshots/transfers.png) |

| 申报台账 | 税局通道 |
|---|---|
| ![申报](docs/screenshots/filing.png) | ![通道](docs/screenshots/taxbureau.png) |

| 数据接入 | 批处理中心 |
|---|---|
| ![数据接入](docs/screenshots/source.png) | ![批处理](docs/screenshots/batch.png) |

| 申报表主表+附表 | 规则与日历 |
|---|---|
| ![申报表](docs/screenshots/filing-forms.png) | ![规则](docs/screenshots/config-advanced.png) |

## License

MIT