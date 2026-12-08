<template>
  <div class="page">
    <div class="table-card">
      <div class="filter-bar">
        <el-input v-model="query.keyword" placeholder="发票号 / 供应商" clearable style="width: 230px"
                  @keyup.enter="search" @clear="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="query.category" placeholder="费用类别" clearable style="width: 140px" @change="search">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="query.status" placeholder="认证状态" clearable style="width: 130px" @change="search">
          <el-option label="待认证" :value="1" />
          <el-option label="已认证" :value="2" />
          <el-option label="已转出" :value="3" />
          <el-option label="异常" :value="4" />
        </el-select>
        <el-date-picker v-model="query.taxPeriod" type="month" value-format="YYYY-MM" placeholder="所属税期"
                        clearable style="width: 150px" @change="search" />
        <el-button type="primary" plain @click="search">查询</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'vat:input:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 录入进项票
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="发票号码" min-width="135">
          <template #default="{ row }">
            <div class="mono" style="font-weight:650;color:#1e293b">{{ row.invoiceNo }}</div>
            <div class="muted" style="font-size:10.5px">{{ row.invoiceCode || '—' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="supplierName" label="供应商" min-width="185" show-overflow-tooltip />
        <el-table-column prop="category" label="类别" width="95" />
        <el-table-column label="金额" width="115" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.amount) }}</span></template>
        </el-table-column>
        <el-table-column label="税率" width="60" align="center">
          <template #default="{ row }">{{ (Number(row.taxRate) * 100).toFixed(0) }}%</template>
        </el-table-column>
        <el-table-column label="税额" width="100" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.taxAmount) }}</span></template>
        </el-table-column>
        <el-table-column prop="taxPeriod" label="税期" width="80" align="center" />
        <el-table-column label="查验" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.verifyStatus === 'VERIFIED' ? 'success' : row.verifyStatus === 'FAILED' ? 'danger' : 'info'"
                    effect="light">
              {{ verifyText(row.verifyStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : row.status === 3 ? 'warning' : row.status === 4 ? 'danger' : 'info'"
                    effect="light">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 4 && row.verifyStatus === 'UNVERIFIED'" v-perm="'vat:input:verify'"
                       link type="primary" @click="verify(row)">查验</el-button>
            <el-button v-if="row.status === 1 && row.verifyStatus === 'VERIFIED'" v-perm="'vat:input:certify'"
                       link type="success" @click="certify(row)">认证</el-button>
            <span v-if="row.status === 2" class="muted" style="font-size:12px">可抵扣</span>
            <span v-if="row.status === 3" class="muted" style="font-size:12px">已转出</span>
            <span v-if="row.status === 4" class="muted" style="font-size:12px">待核实</span>
          </template>
        </el-table-column>
        <template #empty><el-empty description="暂无进项发票" :image-size="90" /></template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="录入进项发票" width="700px" destroy-on-close>
      <el-form label-width="96px">
        <div class="form-grid">
          <el-form-item label="发票代码">
            <el-input v-model="form.invoiceCode" placeholder="如 031001" />
          </el-form-item>
          <el-form-item label="发票号码" required>
            <el-input v-model="form.invoiceNo" placeholder="发票号码" />
          </el-form-item>
          <el-form-item label="供应商" required>
            <el-input v-model="form.supplierName" />
          </el-form-item>
          <el-form-item label="供应商税号">
            <el-input v-model="form.supplierTaxNo" />
          </el-form-item>
          <el-form-item label="费用类别">
            <el-select v-model="form.category" style="width:100%">
              <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>
          <el-form-item label="发票类型">
            <el-select v-model="form.invoiceType" style="width:100%">
              <el-option label="增值税专用发票" value="SPECIAL" />
              <el-option label="增值税普通发票" value="NORMAL" />
              <el-option label="电子发票" value="ELECTRONIC" />
            </el-select>
          </el-form-item>
          <el-form-item label="不含税金额" required>
            <el-input-number v-model="form.amount" :min="0" :precision="2" :controls="false" style="width:100%" />
          </el-form-item>
          <el-form-item label="税率">
            <el-select v-model="form.taxRate" style="width:100%">
              <el-option label="6%" :value="0.06" />
              <el-option label="9%" :value="0.09" />
              <el-option label="13%" :value="0.13" />
              <el-option label="3%" :value="0.03" />
              <el-option label="0%" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item label="税额" required>
            <el-input-number v-model="form.taxAmount" :min="0" :precision="2" :controls="false" style="width:100%" />
          </el-form-item>
          <el-form-item label="开票日期">
            <el-date-picker v-model="form.invoiceDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
          </el-form-item>
          <el-form-item label="所属税期">
            <el-date-picker v-model="form.taxPeriod" type="month" value-format="YYYY-MM" style="width:100%" />
          </el-form-item>
          <el-form-item label="可抵扣">
            <el-switch v-model="form.deductibleFlag" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </div>
        <el-form-item label="备注">
          <el-input v-model="form.remark" maxlength="255" />
        </el-form-item>
        <div class="preview-box">
          <span>价税合计</span>
          <strong class="money">¥ {{ money(Number(form.amount || 0) + Number(form.taxAmount || 0)) }}</strong>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { inputApi } from '@/api'
import { money } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', category: '', status: undefined as any, taxPeriod: '' })
const form = reactive<any>({})
const categories = ['手续费佣金', '车险维修', '救援服务', '公估费', '房租', 'IT服务', '广告费', '咨询费', '差旅费', '办公用品', '水电费', '运输费', '其他']

function verifyText(status: string) {
  return status === 'VERIFIED' ? '已查验' : status === 'FAILED' ? '查验失败' : '未查验'
}

function statusText(status: number) {
  return status === 2 ? '已认证' : status === 3 ? '已转出' : status === 4 ? '异常' : '待认证'
}

async function load() {
  loading.value = true
  try {
    const res: any = await inputApi.invoices({ ...query })
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function openCreate() {
  const now = new Date()
  const period = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
  Object.assign(form, {
    invoiceCode: '031001', invoiceNo: '', supplierName: '', supplierTaxNo: '', category: '手续费佣金',
    invoiceType: 'SPECIAL', amount: 1000, taxRate: 0.06, taxAmount: 60,
    invoiceDate: now.toISOString().slice(0, 10), taxPeriod: period, deductibleFlag: 1, remark: ''
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.invoiceNo || !form.supplierName) {
    ElMessage.warning('请填写发票号码与供应商')
    return
  }
  saving.value = true
  try {
    await inputApi.createInvoice({ ...form })
    ElMessage.success('进项发票已录入')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function verify(row: any) {
  await ElMessageBox.confirm(`确认查验发票「${row.invoiceNo}」吗？`, '发票查验', { type: 'info' })
  const res: any = await inputApi.verify(row.id)
  ElMessage.success(res.msg || '查验通过')
  load()
}

async function certify(row: any) {
  await ElMessageBox.confirm(`确认勾选认证发票「${row.invoiceNo}」吗？`, '勾选认证', { type: 'warning' })
  await inputApi.certify(row.id)
  ElMessage.success('认证成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.spacer {
  flex: 1;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.preview-box {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #eff6ff, #f0fdfa);
  border: 1px solid #dbeafe;
}

.preview-box span {
  font-size: 12px;
  color: var(--muted);
}

.preview-box strong {
  font-size: 18px;
  color: var(--ink);
}
</style>