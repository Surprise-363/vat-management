# VAT Manager · AI Agent 协作指南

本文件是后续 AI Agent 和工程师进入本仓库的入口。目标是让改动**可验证、可回滚、符合现有架构**，避免把财险增值税系统做成演示页面。

## 1. 项目定位

面向财产保险公司的增值税管理系统（P0 生产形态），覆盖：

- 数据接入：核心/收付费/理赔/佣金源事件 staging、转换、开票请求
- 销项：保费价税分离、蓝票、免税票、红冲
- 进项：发票查验、勾选认证、进项转出（费控/收付费/手工）
- 申报：主表 + 附表一/二/四 + 减免税明细 + 附加税费，栏次取数与表间勾稽
- 批处理：8 个作业、Cron/手动触发、实例与步骤日志
- 对账、税局通道 Mock、税政规则/映射/税期日历/通道/总分机构配置

**不是**：真实税局直连系统、完整税务中台、AI 产品。税局通道当前为 Mock，真实接入需要证书、准入、接口文档和测试环境。

## 2. 快速事实

| 项 | 值 |
|---|---|
| 后端 | Spring Boot 3.5.3 + MyBatis-Plus 3.5.12 + MySQL 8 + JWT |
| 前端 | Vue 3.5 + Element Plus 2.9 + ECharts 5 + Vite 6 |
| 后端端口 | `8083` |
| 前端端口 | `5175` |
| 数据库 | `vat_management`（VM `192.168.113.101`，本地配置见 `db-config.cmd`，已 gitignore） |
| 演示账号 | `admin` / `taxmanager` / `taxops`，密码 `admin123` |
| 当前提交 | `0b24765` |
| 验证结果 | API 28/28；浏览器 20 项；申报表 6 张/40 栏/7 项勾稽 |

## 3. 目录

```text
backend/src/main/java/com/vat/
├─ source/     源事件、转换、开票请求
├─ batch/      作业定义、调度、实例/步骤日志
├─ output/     保单、销项发票、开票/红冲
├─ input/      进项发票、转出、集成日志
├─ filing/     申报表、模板引擎、对账
├─ taxbureau/  TaxBureauGateway 与 Mock
├─ master/     税率、税码、主体、规则、映射、日历、通道
├─ dashboard/  工作台
└─ system/     认证、用户、角色、权限

frontend/src/views/
├─ source/     数据接入
├─ batch/      批处理中心
├─ output/     保单与开票、销项发票
├─ input/      进项发票、进项转出
├─ filing/     申报台账 + 主表/附表
├─ recon/      对账中心
├─ taxbureau/  税局通道
└─ config/     基础配置 + 规则与日历
```

## 4. 常用命令

```bat
REM 构建
build-backend.cmd
build-frontend.cmd

REM 启动（需先配置 db-config.cmd）
start-backend.cmd
start-frontend.cmd

REM 验证
node scripts/api-smoke.mjs
node scripts/ui-smoke.mjs

REM 清理冒烟数据（MySQL 客户端执行）
scripts/cleanup-smoke.sql
```

验证地址：

- 后端健康：`http://127.0.0.1:8083/actuator/health`
- 前端：`http://127.0.0.1:5175`
- API 文档：无 Swagger，接口见 `README.md` 和 Controller。

## 5. 核心规则

- 保费价税分离：`不含税 = 含税保费 ÷ (1 + 税率)`，税额取差额，保留 2 位。
- 免税：农险、出口货物保险等 `exempt_flag=1`，税额为 0。
- 红冲：红字发票金额/税额取负，关联原蓝票；原蓝票与保单状态同步。
- 进项转出：
  - 费控逐票推送，校验发票状态、认证状态、剩余余额、幂等键；
  - 收付费按 `无法划分进项 × 免税销售额 ÷ 全部销售额` 重算校验。
- 申报：
  - `可抵扣 = max(0, 进项 - 转出)`
  - `应纳税额 = max(0, 销项 - 可抵扣 - 上期留抵)`
  - 附加税费 12%（城建 7% + 教育 3% + 地方教育 2%）
  - 主表与附表一/二/四、减免税、附加税费之间 7 项勾稽。
- 批处理：作业默认停用；手动触发和 Cron 共用 `BatchJobService`；单机互斥，未接分布式锁。

## 6. 代码约定

- 后端包名 `com.vat.*`，Controller → Service → Mapper，Mapper 使用 MyBatis-Plus `BaseMapper`。
- 请求 DTO 优先用嵌套静态类，避免为简单入参新增文件。
- 金额统一 `BigDecimal`，保留 2 位；禁止 `double` 参与税额计算。
- 税期统一 `yyyy-MM`，日期 `yyyy-MM-dd`。
- 前端沿用 `theme-vat.css` 变量和现有表格/弹窗样式；新增页面必须加入路由、菜单和权限点。
- 权限点使用 `vat:<module>:<action>`；新增权限同步 `PermCatalog` 和种子角色。
- 配置类数据必须带 `status`、生效日期/优先级（如适用），不要写死在业务代码。

## 7. 禁止事项

- 不要提交 `db-config.cmd`、日志、`target/`、`node_modules/`、`dist/`。
- 不要在代码、文档、日志中写真实税号、证书、口令、AppSecret。
- 不要绕过 `TaxBureauGateway` 直接写真实税局调用。
- 不要把批处理作业默认设为启用；演示数据会被自动处理。
- 不要在没有验证的情况下修改申报表栏次或计算公式。

## 8. 改动完成标准

至少满足：

1. `build-backend.cmd` 和 `build-frontend.cmd` 通过；
2. `node scripts/api-smoke.mjs` 全部通过；
3. `node scripts/ui-smoke.mjs` 无 console/page/network 错误；
4. 申报表 `forms` 为 6 张、`validate` 全部 OK；
5. 更新 `README.md` 或 `docs/verification.md` 的验证结果；
6. 提交信息说明“为什么”而不只是“改了什么”。

## 9. 生产注意

上线前必须替换/确认：

- `JWT_SECRET`、数据库口令、`INTEGRATION_KEY`；
- 税局证书、乐企/电子税务局准入、IP 白名单；
- 真实核心/收付费/理赔/佣金接口与幂等键；
- 税务专家复核申报表模板、税率、免税与转出规则；
- 安全评审、审批流、职责分离、审计和归档。

## 10. 文档索引

- [README](README.md)
- [AI-native 开发说明](docs/AI_NATIVE.md)
- [P0 规格](docs/spec/P0.md)
- [ADR](docs/adr/)
- [P0 任务清单](docs/tasks/P0.md)
- [验证报告](docs/verification.md)