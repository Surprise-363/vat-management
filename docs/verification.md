# 验证报告 · VAT Manager P0

## 1. 环境

| 项 | 值 |
|---|---|
| 日期 | 2026-12-08 |
| 系统 | Windows 10.0.26300（x64） |
| 运行时 | Java 25（Maven target 21） |
| Node | 24.15.0 |
| 数据库 | MySQL 8.4，VM `192.168.113.101`，库 `vat_management` |
| 后端 | `http://127.0.0.1:8083` |
| 前端 | `http://127.0.0.1:5175` |
| 提交 | `0b24765` |

## 2. 构建

```bat
build-backend.cmd
build-frontend.cmd
```

结果：

- 后端 Maven package 通过；
- 前端 Vite build 通过；
- 前端构建仅有 chunk 体积提示，无错误。

## 3. API 冒烟

```bash
node scripts/api-smoke.mjs
```

结果：**28/28 通过**。

覆盖：

- 登录、工作台、保单/进项/转出台账；
- 新增保单、价税分离、开票、红冲；
- 进项录入、查验、认证；
- 费控转出、幂等、手工转出、收付费比例转出；
- 申报表生成、对账、税局状态/日志；
- 数据接入源事件、批处理作业/执行；
- 税政规则、映射、税期日历、农险税政解析；
- 申报表主表+附表、表间勾稽。

> 冒烟会写入测试数据；最后使用 `scripts/cleanup-smoke.sql` 清理，并重新生成当期申报表。

## 4. 浏览器巡检

```bash
node scripts/ui-smoke.mjs
```

结果：**20 项通过**，`CONSOLE_ERRORS=0`、`PAGE_ERRORS=0`、`FAILED_REQUESTS=0`。

覆盖页面：

- 登录、税务工作台；
- 保单与开票、销项发票；
- 进项发票、进项转出；
- 申报台账、对账中心；
- 数据接入、批处理中心；
- 税局通道、基础配置、用户、角色。

交互：

- 新增保单弹窗；
- 收付费推送弹窗；
- 配置页签切换与“规则与日历”；
- 申报详情“主表+附表”；
- 批处理运行确认框。

截图：`docs/screenshots/`（login、dashboard、policies、sales-invoices、input-invoices、transfers、filing、filing-forms、recon、source、batch、taxbureau、config、config-advanced、users、roles）。

## 5. 业务数据核验

税期 `2026-12`：

| 项目 | 金额 |
|---|---:|
| 销项税额 | 6,396.23 |
| 进项税额 | 7,700.00 |
| 进项转出 | 5,230.00 |
| 上期留抵 | 2,219.92 |
| 本期可抵扣进项 | 2,470.00 |
| 应纳税额 | 1,706.31 |
| 附加税费 | 204.76 |
| 应缴合计 | 1,911.07 |

申报表：

- 表单 6 张：`VAT_MAIN_2026`、`VAT_S1_2026`、`VAT_S2_2026`、`VAT_S4_2026`、`VAT_EXEMPT_2026`、`VAT_SURTAX_2026`；
- 栏次 40 个；
- 勾稽 7/7：`OK,OK,OK,OK,OK,OK,OK`。

数据接入：

- 4 条源事件已转换；
- 1 个待开票请求；
- 保单 19 张、进项发票 28 张、进项转出 7 条。

批处理：

- 8 个作业定义；
- 手动执行 `SOURCE_TRANSFORM`、`RECON`、`RETURN_GENERATE` 均生成实例/步骤日志；
- 作业默认停用，避免演示数据被自动处理。

## 6. 健康与登录

```bash
curl http://127.0.0.1:8083/actuator/health
```

返回 `status=UP`，数据库 `UP`。

```bash
curl -X POST http://127.0.0.1:8083/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

返回 `code=200` 和 accessToken。

前端代理验证：

```bash
curl -X POST http://127.0.0.1:5175/api/auth/login ...
```

同样返回 200。

## 7. 复现步骤

1. 启动 MySQL VM（`192.168.113.101`）；
2. 配置 `db-config.cmd`；
3. `start-backend.cmd`，等待 `actuator/health` 为 UP；
4. `start-frontend.cmd`；
5. 执行 `node scripts/api-smoke.mjs`；
6. 执行 `node scripts/ui-smoke.mjs`；
7. 需要清理时执行 `scripts/cleanup-smoke.sql`，再生成当期申报表。

## 8. 已知边界

- 税局通道为 Mock，不是真实申报能力；
- 源系统为模拟事件，真实核心/收付费/理赔/佣金接口未接；
- 批处理为单机调度，未接分布式锁；
- 附表三/五未启用；
- 未实现审批流、职责分离、完整审计；
- 未实现发票 OCR/OFD/影像归档；
- 验证数字对应本地演示库，换库后需重新生成申报表并复核。

## 9. 证据

- GitHub：`https://github.com/Surprise-363/vat-management`，`main=0b24765`；
- 截图：`docs/screenshots/`；
- 冒烟脚本：`scripts/api-smoke.mjs`、`scripts/ui-smoke.mjs`；
- 清理脚本：`scripts/cleanup-smoke.sql`。