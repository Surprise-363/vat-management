const BASE = process.env.BASE_URL || 'http://127.0.0.1:8083'
const now = new Date()
const pad = (n) => String(n).padStart(2, '0')
const today = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`
const period = `${now.getFullYear()}-${pad(now.getMonth() + 1)}`
const suffix = String(Date.now()).slice(-6)

let token = ''
const results = []

async function api(path, options = {}) {
  const headers = { ...(options.headers || {}) }
  if (options.body !== undefined) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = `Bearer ${token}`
  const resp = await fetch(`${BASE}${path}`, {
    method: options.method || 'GET',
    headers,
    body: options.body === undefined ? undefined : JSON.stringify(options.body)
  })
  const text = await resp.text()
  let body
  try {
    body = text ? JSON.parse(text) : null
  } catch {
    throw new Error(`${path} 返回非 JSON：${text.slice(0, 200)}`)
  }
  if (!resp.ok || !body || body.code !== 200) {
    throw new Error(`${path} -> HTTP ${resp.status} ${body?.msg || text.slice(0, 200)}`)
  }
  return body
}

async function check(name, fn) {
  try {
    const detail = await fn()
    results.push({ name, ok: true, detail })
    console.log(`PASS  ${name}${detail ? ' · ' + detail : ''}`)
  } catch (e) {
    results.push({ name, ok: false, detail: e.message })
    console.error(`FAIL  ${name} · ${e.message}`)
  }
}

async function main() {
  console.log(`VAT smoke @ ${BASE} · period=${period} · suffix=${suffix}`)

  await check('登录', async () => {
    const res = await api('/api/auth/login', {
      method: 'POST',
      body: { username: 'admin', password: 'admin123' }
    })
    token = res.data.accessToken
    if (!token) throw new Error('未返回 accessToken')
    return `token ${token.length} chars`
  })
  if (!token) throw new Error('登录失败，终止冒烟')

  await check('工作台', async () => {
    const res = await api(`/api/dashboard/overview?taxPeriod=${period}`)
    if (!res.data.kpi) throw new Error('缺少 kpi')
    return `销项 ${res.data.kpi.outputTax} / 进项 ${res.data.kpi.inputTax}`
  })

  await check('销项保单列表', async () => {
    const res = await api('/api/output/policies?page=1&size=5')
    if (!Array.isArray(res.data.records)) throw new Error('records 非数组')
    return `${res.data.total} 条`
  })

  await check('进项发票列表', async () => {
    const res = await api('/api/input/invoices?page=1&size=5')
    if (!Array.isArray(res.data.records)) throw new Error('records 非数组')
    return `${res.data.total} 条`
  })

  await check('进项转出台账', async () => {
    const res = await api('/api/input/transfers?page=1&size=5')
    if (!Array.isArray(res.data.records)) throw new Error('records 非数组')
    return `${res.data.total} 条`
  })

  let policyId
  let salesInvoiceId
  await check('新增保单并价税分离', async () => {
    const res = await api('/api/output/policies', {
      method: 'POST',
      body: {
        holderName: '冒烟测试投保人',
        productName: '冒烟测试险种',
        insuranceType: '车险',
        orgId: 1,
        premiumAmount: 10600,
        taxRate: 0.06,
        issueDate: today,
        taxPeriod: period
      }
    })
    policyId = res.data.id
    if (Number(res.data.taxAmount) !== 600) throw new Error(`税额应为 600，实际 ${res.data.taxAmount}`)
    return `policy#${policyId} 税额 ${res.data.taxAmount}`
  })

  await check('保单开票', async () => {
    if (!policyId) throw new Error('无保单')
    const res = await api(`/api/output/policies/${policyId}/invoice`, { method: 'POST' })
    salesInvoiceId = res.data.id
    if (res.data.status !== 2) throw new Error(`开票状态 ${res.data.status}`)
    return `${res.data.invoiceNo} 税额 ${res.data.taxAmount}`
  })

  await check('发票红冲', async () => {
    if (!salesInvoiceId) throw new Error('无发票')
    const res = await api(`/api/output/invoices/${salesInvoiceId}/red`, {
      method: 'POST',
      body: { reason: '冒烟测试红冲' }
    })
    if (res.data.status !== 2 || Number(res.data.taxAmount) !== -600) {
      throw new Error(`红票状态 ${res.data.status} 税额 ${res.data.taxAmount}`)
    }
    return `${res.data.invoiceNo} 税额 ${res.data.taxAmount}`
  })

  let inputInvoiceId
  await check('录入进项发票', async () => {
    const res = await api('/api/input/invoices', {
      method: 'POST',
      body: {
        invoiceCode: 'SMOKE',
        invoiceNo: `S${suffix}`,
        supplierName: '冒烟测试供应商',
        category: '咨询费',
        amount: 1000,
        taxRate: 0.06,
        taxAmount: 60,
        invoiceDate: today,
        taxPeriod: period
      }
    })
    inputInvoiceId = res.data.id
    return `input#${inputInvoiceId} 税额 ${res.data.taxAmount}`
  })

  await check('进项查验', async () => {
    if (!inputInvoiceId) throw new Error('无进项发票')
    const res = await api(`/api/input/invoices/${inputInvoiceId}/verify`, { method: 'POST' })
    if (res.data.verifyStatus !== 'VERIFIED') throw new Error(res.data.verifyStatus)
    return 'VERIFIED'
  })

  await check('进项勾选认证', async () => {
    if (!inputInvoiceId) throw new Error('无进项发票')
    const res = await api(`/api/input/invoices/${inputInvoiceId}/certify`, { method: 'POST' })
    if (res.data.status !== 2) throw new Error(`status ${res.data.status}`)
    return 'CERTIFIED'
  })

  await check('费控转出推送', async () => {
    const res = await api('/api/integration/fee-control/transfers', {
      method: 'POST',
      headers: { 'X-Integration-Key': 'vat-demo-key' },
      body: {
        idempotencyKey: `SMOKE-FEE-${suffix}`,
        sourceSystem: 'FEE_CONTROL',
        items: [{
          invoiceCode: 'SMOKE',
          invoiceNo: `S${suffix}`,
          sourceBillNo: `SMOKE-BILL-${suffix}`,
          reasonCode: 'EXEMPT_PROJECT',
          transferAmount: 50
        }]
      }
    })
    if (res.data.successCount !== 1) throw new Error(JSON.stringify(res.data))
    return 'successCount=1'
  })

  await check('费控转出幂等', async () => {
    const res = await api('/api/integration/fee-control/transfers', {
      method: 'POST',
      headers: { 'X-Integration-Key': 'vat-demo-key' },
      body: {
        idempotencyKey: `SMOKE-FEE-${suffix}`,
        sourceSystem: 'FEE_CONTROL',
        items: [{
          invoiceCode: 'SMOKE',
          invoiceNo: `S${suffix}`,
          sourceBillNo: `SMOKE-BILL-${suffix}`,
          reasonCode: 'EXEMPT_PROJECT',
          transferAmount: 50
        }]
      }
    })
    if (res.data.duplicate !== true) throw new Error(JSON.stringify(res.data))
    return 'duplicate=true'
  })

  await check('手工转出', async () => {
    if (!inputInvoiceId) throw new Error('无进项发票')
    const res = await api('/api/input/transfers/manual', {
      method: 'POST',
      body: {
        taxPeriod: period,
        inputInvoiceId,
        reasonCode: 'OTHER',
        transferAmount: 10,
        remark: '冒烟测试手工转出'
      }
    })
    if (res.data.status !== 2) throw new Error(`status ${res.data.status}`)
    return `transfer#${res.data.id}`
  })

  await check('收付费比例转出推送', async () => {
    const res = await api('/api/integration/payment/transfers', {
      method: 'POST',
      headers: { 'X-Integration-Key': 'vat-demo-key' },
      body: {
        idempotencyKey: `SMOKE-PAY-${suffix}`,
        taxPeriod: `2099-${pad((Number(suffix) % 12) + 1)}`,
        exemptSales: 80000,
        totalSales: 200000,
        undividedInputTax: 10000,
        transferAmount: 4000
      }
    })
    if (Number(res.data.transferAmount) !== 4000) throw new Error(JSON.stringify(res.data))
    return `ratio ${res.data.ratio}`
  })

  await check('生成当期申报表', async () => {
    const res = await api('/api/filing/returns/generate', {
      method: 'POST',
      body: { taxPeriod: period, orgId: 1 }
    })
    const d = res.data
    const expected = Math.max(0, Number(d.outputTax) - Math.max(0, Number(d.inputTax) - Number(d.transferOut)) - Number(d.openingCredit))
    if (Math.abs(expected - Number(d.payableTax)) > 0.02) {
      throw new Error(`应纳税额不符：期望 ${expected.toFixed(2)} 实际 ${d.payableTax}`)
    }
    return `应纳税额 ${d.payableTax} / 附加 ${d.surcharge}`
  })

  await check('申报对账', async () => {
    const res = await api(`/api/filing/recon?taxPeriod=${period}`)
    if (!Array.isArray(res.data.checks) || res.data.checks.length < 4) throw new Error('缺少对账项')
    return res.data.status
  })

  await check('税局通道状态', async () => {
    const res = await api('/api/tax-bureau/status')
    if (res.data.mode !== 'mock') throw new Error(res.data.mode)
    return `mode=${res.data.mode}`
  })

  await check('税局调用日志', async () => {
    const res = await api('/api/tax-bureau/logs?page=1&size=5')
    if (!Array.isArray(res.data.records)) throw new Error('records 非数组')
    return `${res.data.total} 条`
  })

  const passed = results.filter(r => r.ok).length
  const failed = results.length - passed
  console.log(`\nRESULT ${passed}/${results.length} passed, ${failed} failed`)
  console.log(`SMOKE_IDS policy=${policyId} salesInvoice=${salesInvoiceId} inputInvoice=${inputInvoiceId} suffix=${suffix}`)
  if (failed > 0) process.exit(1)
}

main().catch((e) => {
  console.error(e)
  process.exit(1)
})