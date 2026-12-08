# ADR 0002 · 源数据先入 staging，再由批处理转换

## 背景

销项和进项数据来自多个源系统：

- 核心业务：保单、批单、退保；
- 收付费：保费实收、退费；
- 理赔：赔款支付、维修、救援、公估；
- 佣金：手续费结算；
- 费控：费用与转出。

如果源系统直接写业务表，会带来口径不一致、重复、无法重放、难以定位错误等问题。

## 决策

1. 源事件统一写入 `src_event` staging，保留源系统、事件 ID、业务号、金额、税额、税期、原始报文、批次号和错误信息。
2. 由批处理 `SOURCE_TRANSFORM` 转换为：
   - 待开票保单；
   - `invoice_request` 开票请求；
   - 待查验进项发票。
3. 开票请求由 `INVOICE_ISSUE` 批处理统一处理。
4. 源事件按 `sourceSystem + sourceEventId` 幂等；失败可重置为 `RECEIVED` 重试。
5. 批处理使用 `batch_job` / `batch_job_instance` / `batch_step_instance` 记录定义、实例和步骤，单机互斥。

## 后果

正向：

- 接入与业务解耦，可重放、可审计；
- 源系统重复推送不会重复入账；
- 开票可批量、可重试；
- 批处理失败可定位到步骤和事件。

代价：

- 当前是单机调度，未接分布式锁/XXL-Job；
- 真实源系统 adapter 仍需接口文档和授权；
- 作业默认停用，避免演示数据被自动处理；
- staging 表需要定期归档/清理。

## 状态

已落地（`src_event`、`invoice_request`、`batch_*`、`SourceTransformService`、`BatchJobService`）。