# AI-native 开发说明

本项目的代码主要由 AI Agent 在当前会话中完成，但“AI-native”在这里指**开发方式**，不是产品运行时能力。

## 1. 什么是本项目的 AI-native

- **是**：Agent 驱动的全链路开发——读取上下文、设计库表/接口/页面、生成代码、构建、启动、API/UI 验证、修复、提交和推送。
- **不是**：产品内置 LLM、RAG、Agent 运行时；VAT Manager 本身是传统 Spring Boot + Vue 企业应用。
- **不是**：无验证的“vibe coding”。每一步都有构建、冒烟或浏览器巡检作为证据。

## 2. 工具链

| 能力 | 工具/方式 |
|---|---|
| 代码与文件 | Qoder Agent + Read/Write/Edit/Grep/Glob |
| 构建 | IDEA 内置 Maven（JDK 21 target）+ npm/Vite |
| 数据 | MySQL 8（VM .101），Spring SQL init |
| API 验证 | `scripts/api-smoke.mjs`（Node fetch） |
| UI 验证 | Playwright Core + 本机 Chromium |
| 版本控制 | Git + GitHub HTTPS（本机经 SOCKS 10808 推送） |
| 上下文 | 会话 + 项目自动记忆（不随仓库提交） |

## 3. 工作闭环

1. **读取规范**：README、现有代码、`AGENTS.md`、项目记忆。
2. **确认范围**：先用 MVP 闭环，再按用户确认的 P0 全量改造。
3. **设计**：库表、状态机、接口、页面、验证点。
4. **实现**：后端 domain + 前端页面 + 脚本。
5. **构建**：Maven/npm，先解决编译与类型问题。
6. **运行**：启动 8083/5175，连接 MySQL。
7. **验证**：API 冒烟、浏览器巡检、截图、金额勾稽。
8. **修复**：日期解析、表格溢出、账期滚动、测试数据余额等。
9. **交付**：提交、推送、更新 README/验证报告。

## 4. 人工介入点

AI 不应替代以下判断：

- 业务范围与优先级（例如先做 P0 还是先做申报表）；
- 税务专家对税率、免税、转出、申报栏次的复核；
- 税局准入、证书、真实接口文档与测试环境；
- 生产安全评审、审批流、职责分离；
- 上线验收与变更审批。

## 5. 可验证产物

- 代码：后端 `com.vat.*`，前端 `views/*`。
- 验证脚本：`scripts/api-smoke.mjs`、`scripts/ui-smoke.mjs`。
- 截图：`docs/screenshots/`。
- 文档：`README.md`、`AGENTS.md`、`docs/spec/P0.md`、`docs/adr/`、`docs/tasks/P0.md`、`docs/verification.md`。
- 提交：`0b24765`。

## 6. 证据链

```text
需求/范围确认
  → 数据库 schema/data
  → 后端接口与前端页面
  → Maven/npm 构建
  → 28 项 API 冒烟
  → 20 项浏览器巡检
  → 6 张申报表/40 栏/7 项勾稽
  → 截图与提交
```

## 7. 边界

- AI 生成的代码必须经过人工代码审查后才能进入生产。
- 当前税局通道是 Mock，不能视为真实申报能力。
- 源系统接入是模拟事件，真实接口需要另行适配。
- 批处理为单机调度，生产需分布式锁/作业平台。
- 文档中的验证数字对应 2026-12-08 的本地环境，环境变化后需重新执行验证。