# VAT Manager · 财险增值税管理系统

面向财产保险公司的增值税管理系统 MVP，覆盖**销项、进项、发票、申报、对账与税局通道适配**。系统按“业、财、税、票、档”一体化思路设计，重点处理财险特有的保费价税分离、免税业务、理赔外购服务进项、费控/收付费两路进项转出，以及交强险之外的车船税边界。

技术栈：Spring Boot 3.5.3 · MyBatis-Plus 3.5.12 · MySQL 8 · JWT · Vue 3 · Element Plus · ECharts。

## 功能范围

| 模块 | 功能 |
|---|---|
| 税务工作台 | 本期销项/进项/转出/应纳税额、待开票保单、待认证进项、异常发票、6 个月趋势、转出来源、进项结构、接口日志 |
| 销项管理 | 保单/保费录入、价税分离、蓝票开具、免税发票、退保/批改红冲、销项发票池、税局回执 |
| 进项管理 | 进项发票录入、查验、勾选认证、手续费/维修/救援/公估/房租/IT/广告等类别、异常票识别 |
| 进项转出 | 费控逐票转出、收付费按免税销售额占比转出、手工调整、余额校验、幂等与失败原因留痕 |
| 申报管理 | 按税期生成申报表、销项/进项/转出/留抵计算、附加税费、提交申报、缴款、完税凭证 |
| 对账中心 | 销项、进项、转出、申报表三方勾稽，分来源展示费控/收付费/手工转出 |
| 税局通道 | `TaxBureauGateway` 适配层、Mock 开票/查验/申报/缴款、请求响应报文留痕 |
| 基础配置 | 税率、税收分类编码、纳税主体 |
| 系统管理 | 用户、角色、菜单/按钮级 RBAC |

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

## 架构

```mermaid
flowchart LR
  Core[核心业务 / 保单] -->|保费、批单、退保| Output[销项管理]
  Fee[费控系统] -->|逐票转出| Input[进项管理]
  Pay[收付费系统] -->|比例转出| Input
  Output --> Invoice[发票管理]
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
                      ↘ TaxBureauGateway → Mock / 生产适配器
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

## 验证

### API 冒烟

```bash
node scripts/api-smoke.mjs
```

当前覆盖 19 项：登录、工作台、保单/进项/转出查询、新增保单、价税分离、开票、红冲、进项录入/查验/认证、费控推送与幂等、手工转出、收付费比例转出、申报生成、对账、税局状态与日志。

> 冒烟会写入测试保单、发票与转出记录，可用 `scripts/cleanup-smoke.sql` 清理后重新生成当期申报表。

### 浏览器巡检

```bash
node scripts/ui-smoke.mjs
```

使用本机 Chromium/Chrome/Edge 执行登录和 11 个页面巡检，并验证新增保单、收付费推送、配置页签交互。可通过 `CHROME_PATH` 指定浏览器；截图输出到 `docs/screenshots/`。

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
│  │  ├─ output/            销项与保单
│  │  ├─ input/             进项、转出、集成日志
│  │  ├─ filing/            申报与对账
│  │  ├─ taxbureau/         税局网关与 Mock 实现
│  │  ├─ master/            税率、税码、纳税主体
│  │  ├─ dashboard/         工作台
│  │  └─ system/            认证、用户、角色
│  └─ src/main/resources/db/ schema.sql / data.sql
├─ frontend/                Vue 3 前端
│  └─ src/views/            登录、工作台、销项、进项、申报、对账、通道、配置
├─ scripts/
│  ├─ api-smoke.mjs         API 冒烟
│  ├─ ui-smoke.mjs          浏览器巡检
│  └─ cleanup-smoke.sql     冒烟数据清理
└─ docs/screenshots/        页面截图
```

## 已知边界

- 税局通道为 Mock，不含真实证书、乐企准入、OFD/XML 版式文件与红字确认单交互细节。
- 申报表为汇总级演示，未逐行映射附列资料全部栏次；总分机构分摊未实现，当前按总公司汇总。
- 未实现批量导入/导出、发票 OCR、影像附件与电子会计档案。
- RBAC 为菜单/按钮级，数据权限为演示级；未实现审批流。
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

## License

MIT