<template>
  <div class="page">
    <div class="filing-head">
      <div class="filing-title">
        <div class="period-chip">{{ period }}</div>
        <div>
          <div class="filing-name">增值税及附加税费申报</div>
          <div class="muted" style="font-size:12px">按当期销项、认证进项与转出台账自动取数</div>
        </div>
      </div>
      <div class="filing-actions">
        <el-date-picker v-model="period" type="month" value-format="YYYY-MM" :clearable="false" style="width:150px" />
        <el-button v-perm="'vat:filing:generate'" type="primary" :loading="generating" @click="generate">
          <el-icon><MagicStick /></el-icon> 生成申报表
        </el-button>
      </div>
    </div>

    <div class="table-card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="taxPeriod" label="税期" width="90" align="center">
          <template #default="{ row }"><span class="mono" style="font-weight:650">{{ row.taxPeriod }}</span></template>
        </el-table-column>
        <el-table-column prop="orgName" label="申报主体" min-width="120">
          <template #default="{ row }">{{ row.orgName || '总公司' }}</template>
        </el-table-column>
        <el-table-column label="销项税额" width="110" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.outputTax) }}</span></template>
        </el-table-column>
        <el-table-column label="进项税额" width="110" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.inputTax) }}</span></template>
        </el-table-column>
        <el-table-column label="进项转出" width="105" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.transferOut) }}</span></template>
        </el-table-column>
        <el-table-column label="应纳税额" width="115" align="right">
          <template #default="{ row }">
            <span class="money amount-strong">¥ {{ money(row.payableTax) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="应缴合计" width="115" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.totalPayable) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.status === 2" v-perm="'vat:filing:submit'" link type="warning"
                       @click="submit(row)">提交申报</el-button>
            <el-button v-if="row.status === 3" v-perm="'vat:filing:pay'" link type="success"
                       @click="pay(row)">缴款</el-button>
          </template>
        </el-table-column>
        <template #empty><el-empty description="该税期暂无申报表" :image-size="90" /></template>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page"
                       @current-change="(p: number) => { query.page = p; load() }" />
      </div>
    </div>

    <el-dialog v-model="detailVisible" title="申报表详情" width="980px" destroy-on-close>
      <div v-if="detail" class="return-sheet">
        <div class="sheet-head">
          <div>
            <div class="sheet-title">增值税及附加税费申报表</div>
            <div class="muted" style="font-size:11.5px">税款所属期：{{ detail.taxPeriod }} · 申报主体：{{ detail.orgName || '总公司' }}</div>
          </div>
          <el-tag :type="statusType(detail.status)" effect="dark">{{ statusText(detail.status) }}</el-tag>
        </div>
        <div class="sheet-grid">
          <div><span>销项税额</span><strong class="money">¥ {{ money(detail.outputTax) }}</strong></div>
          <div><span>进项税额</span><strong class="money">¥ {{ money(detail.inputTax) }}</strong></div>
          <div><span>进项税额转出</span><strong class="money">¥ {{ money(detail.transferOut) }}</strong></div>
          <div><span>上期留抵税额</span><strong class="money">¥ {{ money(detail.openingCredit) }}</strong></div>
          <div><span>本期可抵扣进项</span><strong class="money">¥ {{ money(detail.deductibleInput) }}</strong></div>
          <div><span>本期应纳税额</span><strong class="money" style="color:#1d4ed8">¥ {{ money(detail.payableTax) }}</strong></div>
          <div><span>附加税费（12%）</span><strong class="money">¥ {{ money(detail.surcharge) }}</strong></div>
          <div><span>本期应缴合计</span><strong class="money" style="color:#b45309">¥ {{ money(detail.totalPayable) }}</strong></div>
          <div><span>期末留抵税额</span><strong class="money">¥ {{ money(detail.creditForward) }}</strong></div>
        </div>
        <div class="sheet-foot">
          <div><span>税局受理号</span><strong class="mono">{{ detail.taxBureauNo || '—' }}</strong></div>
          <div><span>提交时间</span><strong>{{ dt(detail.submittedAt) }}</strong></div>
          <div><span>缴款时间</span><strong>{{ dt(detail.paidAt) }}</strong></div>
          <div><span>完税凭证</span><strong class="mono">{{ detail.voucherNo || '—' }}</strong></div>
        </div>
        <ReturnForms :key="detail.id + '-' + detail.status" :return-id="detail.id" />
      </div>
      <template #footer><el-button @click="detailVisible = false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { filingApi } from '@/api'
import { dt, money } from '@/utils/format'
import ReturnForms from './components/ReturnForms.vue'

const loading = ref(false)
const generating = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const period = ref(new Date().toISOString().slice(0, 7))
const query = reactive({ page: 1, size: 10 })
const detailVisible = ref(false)
const detail = ref<any>(null)

function statusText(status: number) {
  return status === 2 ? '已生成' : status === 3 ? '已申报' : status === 4 ? '已缴款' : status === 5 ? '申报失败' : '草稿'
}

function statusType(status: number) {
  return status === 4 ? 'success' : status === 3 ? 'primary' : status === 5 ? 'danger' : 'warning'
}

async function load() {
  loading.value = true
  try {
    const res: any = await filingApi.returns({ ...query })
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function generate() {
  generating.value = true
  try {
    const res: any = await filingApi.generate(period.value)
    ElMessage.success(`申报表已生成，本期应纳税额 ¥ ${money(res.data.payableTax)}`)
    query.page = 1
    load()
  } finally {
    generating.value = false
  }
}

async function submit(row: any) {
  await ElMessageBox.confirm(`确认提交 ${row.taxPeriod} 申报表吗？提交后不可重新生成。`, '提交申报', { type: 'warning' })
  const res: any = await filingApi.submit(row.id)
  ElMessage.success(`申报成功：${res.data.taxBureauNo}`)
  load()
}

async function pay(row: any) {
  await ElMessageBox.confirm(`确认缴纳 ${row.taxPeriod} 税款及附加 ¥ ${money(row.totalPayable)} 吗？`, '申报缴款', { type: 'warning' })
  const res: any = await filingApi.pay(row.id)
  ElMessage.success(`缴款成功：${res.data.voucherNo}`)
  load()
}

function showDetail(row: any) {
  detail.value = row
  detailVisible.value = true
}

onMounted(load)
</script>

<style scoped>
.filing-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
  padding: 18px 20px;
  border-radius: 18px;
  background: linear-gradient(120deg, #0f1c34 0%, #12284a 58%, #0f3b3a 100%);
  color: #e8efff;
  box-shadow: 0 24px 50px -34px rgba(8, 15, 30, 0.8);
}

.filing-title {
  display: flex;
  align-items: center;
  gap: 14px;
}

.period-chip {
  padding: 12px 16px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(147, 197, 253, 0.22);
  font-family: 'JetBrains Mono', Consolas, monospace;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
  color: #bfdbfe;
}

.filing-name {
  font-size: 17px;
  font-weight: 750;
  letter-spacing: 0.4px;
}

.filing-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.return-sheet {
  border: 1px solid var(--line);
  border-radius: 14px;
  overflow: hidden;
}

.sheet-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 18px;
  background: linear-gradient(135deg, #eff6ff, #f0fdfa);
  border-bottom: 1px solid var(--line);
}

.sheet-title {
  font-size: 16px;
  font-weight: 750;
  color: var(--ink);
}

.sheet-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
}

.sheet-grid > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 18px;
  border-bottom: 1px dashed var(--line);
  font-size: 12.5px;
}

.sheet-grid > div:nth-child(odd) {
  border-right: 1px dashed var(--line);
}

.sheet-grid span,
.sheet-foot span {
  color: var(--muted);
}

.sheet-foot {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
  background: #fbfcff;
}

.sheet-foot > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 18px;
  font-size: 12px;
}
</style>