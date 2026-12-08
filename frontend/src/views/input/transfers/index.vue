<template>
  <div class="page">
    <div class="kpi-grid transfer-kpis">
      <div class="kpi-card">
        <div class="kpi-label">费控转出</div>
        <div class="kpi-value money">¥ {{ money(totals.FEE_CONTROL) }}</div>
        <div class="kpi-foot">逐票校验，直接归属转出</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">收付费转出</div>
        <div class="kpi-value money">¥ {{ money(totals.PAYMENT) }}</div>
        <div class="kpi-foot">按免税销售额占比计算</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">手工调整</div>
        <div class="kpi-value money">¥ {{ money(totals.MANUAL) }}</div>
        <div class="kpi-foot">补录与特殊场景</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">转出合计</div>
        <div class="kpi-value money">¥ {{ money(totals.ALL) }}</div>
        <div class="kpi-foot">{{ rows.length }} 条转出记录</div>
      </div>
    </div>

    <div class="table-card">
      <div class="filter-bar">
        <el-date-picker v-model="query.taxPeriod" type="month" value-format="YYYY-MM" placeholder="所属税期"
                        clearable style="width: 150px" @change="load" />
        <el-select v-model="query.source" placeholder="来源" clearable style="width: 140px" @change="load">
          <el-option label="费控系统" value="FEE_CONTROL" />
          <el-option label="收付费系统" value="PAYMENT" />
          <el-option label="手工调整" value="MANUAL" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px" @change="load">
          <el-option label="已接收" :value="1" />
          <el-option label="已校验" :value="2" />
          <el-option label="校验失败" :value="3" />
          <el-option label="已入表" :value="4" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="发票号 / 单据号 / 原因" clearable style="width: 230px"
                  @keyup.enter="load" @clear="load">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" plain @click="load">查询</el-button>
        <span class="spacer"></span>
        <div class="action-group">
          <el-button v-perm="'vat:transfer:import'" @click="openFee">
            <el-icon><Upload /></el-icon> 模拟费控
          </el-button>
          <el-button v-perm="'vat:transfer:import'" @click="openPayment">
            <el-icon><Download /></el-icon> 模拟收付费
          </el-button>
          <el-button v-perm="'vat:transfer:manual'" type="primary" @click="openManual">
            <el-icon><Plus /></el-icon> 手工转出
          </el-button>
        </div>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="taxPeriod" label="税期" width="90" align="center" />
        <el-table-column label="来源" width="110">
          <template #default="{ row }">
            <span class="source-pill" :class="'source-' + row.source">{{ sourceText(row.source) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="发票 / 单据" min-width="180">
          <template #default="{ row }">
            <div class="mono" style="font-size:12px;color:#334155">{{ row.invoiceNo || row.sourceBillNo || '—' }}</div>
            <div class="muted" style="font-size:10.5px">{{ row.sourceBillNo || row.externalId || '—' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="reasonName" label="转出原因" width="140" />
        <el-table-column label="转出税额" width="125" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.transferAmount) }}</span></template>
        </el-table-column>
        <el-table-column label="比例" width="85" align="center">
          <template #default="{ row }">
            <span v-if="row.ratio !== null && row.ratio !== undefined">{{ (Number(row.ratio) * 100).toFixed(2) }}%</span>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="95" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 4 ? 'success' : row.status === 2 ? 'primary' : row.status === 3 ? 'danger' : 'info'"
                    effect="light">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="校验信息" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span :class="row.status === 3 ? 'diff-bad' : 'muted'" style="font-size:11.5px">
              {{ row.errorMsg || row.remark || '—' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="外部单号" min-width="160">
          <template #default="{ row }"><span class="mono muted" style="font-size:11px">{{ row.externalId || '—' }}</span></template>
        </el-table-column>
        <template #empty><el-empty description="暂无转出记录" :image-size="90" /></template>
      </el-table>
    </div>

    <el-dialog v-model="feeVisible" title="模拟费控系统推送" width="620px" destroy-on-close>
      <el-alert type="info" :closable="false" show-icon
                title="费控按发票逐票推送转出，VAT 系统校验余额后入台账" style="margin-bottom:16px" />
      <el-form label-width="100px">
        <el-form-item label="幂等键">
          <el-input v-model="feeForm.idempotencyKey" disabled />
        </el-form-item>
        <el-form-item label="进项发票" required>
          <el-select v-model="feeForm.invoiceNo" filterable style="width:100%" placeholder="选择已认证进项发票"
                     @change="onFeeInvoiceChange">
            <el-option v-for="inv in invoiceOptions" :key="inv.id"
                       :label="`${inv.invoiceNo} · ${inv.supplierName} · 税额 ${money(inv.taxAmount)}`"
                       :value="inv.invoiceNo" />
          </el-select>
        </el-form-item>
        <el-form-item label="费控单号">
          <el-input v-model="feeForm.sourceBillNo" />
        </el-form-item>
        <el-form-item label="转出原因">
          <el-select v-model="feeForm.reasonCode" style="width:100%">
            <el-option v-for="r in reasons" :key="r.value" :label="r.label" :value="r.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="转出税额" required>
          <el-input-number v-model="feeForm.transferAmount" :min="0.01" :precision="2" :controls="false"
                           style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feeVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitFee">推送</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="paymentVisible" title="模拟收付费系统推送" width="620px" destroy-on-close>
      <el-alert type="info" :closable="false" show-icon
                title="收付费按免税销售额占比计算无法划分进项转出，VAT 系统重算比例并校验" style="margin-bottom:16px" />
      <el-form label-width="120px">
        <el-form-item label="幂等键">
          <el-input v-model="paymentForm.idempotencyKey" disabled />
        </el-form-item>
        <el-form-item label="所属税期" required>
          <el-date-picker v-model="paymentForm.taxPeriod" type="month" value-format="YYYY-MM" style="width:100%" />
        </el-form-item>
        <el-form-item label="免税销售额" required>
          <el-input-number v-model="paymentForm.exemptSales" :min="0" :precision="2" :controls="false"
                           style="width:100%" @change="calcPayment" />
        </el-form-item>
        <el-form-item label="全部销售额" required>
          <el-input-number v-model="paymentForm.totalSales" :min="0.01" :precision="2" :controls="false"
                           style="width:100%" @change="calcPayment" />
        </el-form-item>
        <el-form-item label="无法划分进项" required>
          <el-input-number v-model="paymentForm.undividedInputTax" :min="0" :precision="2" :controls="false"
                           style="width:100%" @change="calcPayment" />
        </el-form-item>
        <el-form-item label="转出税额" required>
          <el-input-number v-model="paymentForm.transferAmount" :min="0" :precision="2" :controls="false"
                           style="width:100%" />
        </el-form-item>
        <div class="calc-hint">
          按比例应转出 <strong class="money">¥ {{ money(paymentExpected) }}</strong>
          <span v-if="paymentForm.totalSales"> · 比例 {{ ((paymentForm.exemptSales / paymentForm.totalSales) * 100).toFixed(2) }}%</span>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="paymentVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitPayment">推送</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="manualVisible" title="手工转出" width="600px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="所属税期" required>
          <el-date-picker v-model="manualForm.taxPeriod" type="month" value-format="YYYY-MM" style="width:100%" />
        </el-form-item>
        <el-form-item label="关联进项票" required>
          <el-select v-model="manualForm.inputInvoiceId" filterable style="width:100%" placeholder="选择已认证发票">
            <el-option v-for="inv in invoiceOptions" :key="inv.id"
                       :label="`${inv.invoiceNo} · ${inv.supplierName} · 税额 ${money(inv.taxAmount)}`"
                       :value="inv.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="转出原因" required>
          <el-select v-model="manualForm.reasonCode" style="width:100%">
            <el-option v-for="r in reasons" :key="r.value" :label="r.label" :value="r.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="转出税额" required>
          <el-input-number v-model="manualForm.transferAmount" :min="0.01" :precision="2" :controls="false"
                           style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="manualForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="manualVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitManual">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { inputApi, integrationApi } from '@/api'
import { money } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const invoiceOptions = ref<any[]>([])
const query = reactive({ taxPeriod: '', source: '', status: undefined as any, keyword: '' })
const feeVisible = ref(false)
const paymentVisible = ref(false)
const manualVisible = ref(false)
const feeForm = reactive<any>({})
const paymentForm = reactive<any>({})
const manualForm = reactive<any>({})

const reasons = [
  { value: 'EXEMPT_PROJECT', label: '免税项目用' },
  { value: 'COLLECTIVE_WELFARE', label: '集体福利' },
  { value: 'PERSONAL_CONSUMPTION', label: '个人消费' },
  { value: 'ABNORMAL_LOSS', label: '非正常损失' },
  { value: 'SIMPLE_TAX', label: '简易计税项目用' },
  { value: 'OTHER', label: '其他' }
]

const totals = computed(() => {
  const t: any = { FEE_CONTROL: 0, PAYMENT: 0, MANUAL: 0, ALL: 0 }
  rows.value.forEach((r) => {
    if (r.status !== 3) {
      const amount = Number(r.transferAmount || 0)
      t[r.source] = (t[r.source] || 0) + amount
      t.ALL += amount
    }
  })
  return t
})

const paymentExpected = computed(() => {
  const total = Number(paymentForm.totalSales || 0)
  if (!total) return 0
  return Math.round(Number(paymentForm.undividedInputTax || 0) * Number(paymentForm.exemptSales || 0) / total * 100) / 100
})

function sourceText(source: string) {
  return source === 'FEE_CONTROL' ? '费控' : source === 'PAYMENT' ? '收付费' : '手工'
}

function statusText(status: number) {
  return status === 4 ? '已入表' : status === 2 ? '已校验' : status === 3 ? '校验失败' : '已接收'
}

function key(prefix: string) {
  return `${prefix}-${new Date().toISOString().slice(0, 10).replace(/-/g, '')}-${String(Date.now()).slice(-6)}`
}

async function load() {
  loading.value = true
  try {
    const res: any = await inputApi.transfers({ ...query, page: 1, size: 200 })
    rows.value = res.data.records || []
  } finally {
    loading.value = false
  }
}

async function loadInvoiceOptions() {
  const res: any = await inputApi.invoices({ page: 1, size: 200 })
  invoiceOptions.value = (res.data.records || []).filter((i: any) => i.status === 2 || i.status === 3)
}

function openFee() {
  Object.assign(feeForm, {
    idempotencyKey: key('FEE'), invoiceNo: '', sourceBillNo: key('FEE-BILL'),
    reasonCode: 'EXEMPT_PROJECT', transferAmount: 0
  })
  feeVisible.value = true
}

function onFeeInvoiceChange(invoiceNo: string) {
  const inv = invoiceOptions.value.find((i: any) => i.invoiceNo === invoiceNo)
  if (inv) feeForm.transferAmount = Number(inv.taxAmount || 0)
}

async function submitFee() {
  if (!feeForm.invoiceNo || !feeForm.transferAmount) {
    ElMessage.warning('请选择发票并填写转出税额')
    return
  }
  saving.value = true
  try {
    const res: any = await integrationApi.feeControl({
      idempotencyKey: feeForm.idempotencyKey,
      sourceSystem: 'FEE_CONTROL',
      items: [{
        invoiceNo: feeForm.invoiceNo,
        sourceBillNo: feeForm.sourceBillNo,
        reasonCode: feeForm.reasonCode,
        transferAmount: feeForm.transferAmount
      }]
    })
    if (res.data.duplicate) {
      ElMessage.info('该幂等键已处理，未重复入账')
    } else if (res.data.failedCount > 0) {
      ElMessage.warning(res.data.items?.[0]?.message || '推送存在失败明细')
    } else {
      ElMessage.success('费控转出已入账')
    }
    feeVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

function openPayment() {
  const now = new Date()
  const period = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
  Object.assign(paymentForm, {
    idempotencyKey: key('PAY'), taxPeriod: period, exemptSales: 80000, totalSales: 200000,
    undividedInputTax: 10000, transferAmount: 4000
  })
  paymentVisible.value = true
}

function calcPayment() {
  paymentForm.transferAmount = paymentExpected.value
}

async function submitPayment() {
  if (!paymentForm.taxPeriod || !paymentForm.totalSales) {
    ElMessage.warning('请填写税期与销售额')
    return
  }
  saving.value = true
  try {
    await integrationApi.payment({ ...paymentForm })
    ElMessage.success('收付费比例转出已入账')
    paymentVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

function openManual() {
  const now = new Date()
  const period = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
  Object.assign(manualForm, {
    taxPeriod: period, inputInvoiceId: undefined, reasonCode: 'OTHER', transferAmount: 0, remark: ''
  })
  manualVisible.value = true
}

async function submitManual() {
  if (!manualForm.inputInvoiceId || !manualForm.transferAmount) {
    ElMessage.warning('请选择进项票并填写转出税额')
    return
  }
  saving.value = true
  try {
    await inputApi.manualTransfer({ ...manualForm })
    ElMessage.success('手工转出已保存')
    manualVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await Promise.all([load(), loadInvoiceOptions()])
})
</script>

<style scoped>
.transfer-kpis {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.spacer {
  flex: 1;
}

.action-group {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.calc-hint {
  margin-left: 100px;
  padding: 10px 14px;
  border-radius: 10px;
  background: #eff6ff;
  color: #1d4ed8;
  font-size: 12px;
}

@media (max-width: 1200px) {
  .transfer-kpis {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>