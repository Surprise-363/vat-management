# ADR 0001 · 税局通道使用 Gateway + Mock

## 背景

项目需要开票、查验、申报、缴款四类税局能力，但当前没有税局证书、乐企准入、电子税务局账号和各省接口文档。直接把税局报文写进业务层会导致：

- 本地无法联调；
- 更换省份/服务商时业务代码大改；
- 请求响应无法审计。

## 决策

引入 `TaxBureauGateway` 接口，定义：

- `issueInvoice`
- `verifyInvoice`
- `submitReturn`
- `pay`

当前实现 `MockTaxBureauGateway`，生成模拟流水号并把请求/响应写入 `integration_log`。业务层只依赖接口，不依赖具体通道。

## 后果

正向：

- 业务层可联调、可演示、可审计；
- 生产替换乐企/电子税务局/服务商时只新增 adapter；
- 报文留痕便于排查。

代价：

- 当前不是真实税局能力，不能用于生产申报；
- Mock 不覆盖 OFD/XML、红字确认单、各省差异报文；
- 生产必须补充证书、准入、白名单、签名验签和税局验收。

## 状态

已落地（`backend/src/main/java/com/vat/taxbureau/`）。