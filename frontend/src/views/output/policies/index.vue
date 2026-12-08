<template>
  <div class="page">
    <div class="table-card">
      <div class="filter-bar">
        <el-input v-model="query.keyword" placeholder="保单号 / 投保人 / 险种" clearable style="width: 240px"
                  @keyup.enter="search" @clear="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px" @change="search">
          <el-option label="待开票" :value="1" />
          <el-option label="已开票" :value="2" />
          <el-option label="已红冲" :value="3" />
        </el-select>
        <el-date-picker v-model="query.taxPeriod" type="month" value-format="YYYY-MM" placeholder="所属税期"
                        clearable style="width: 150px" @change="search" />
        <el-button type="primary" plain @click="search">查询</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'vat:output:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增保单
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="policyNo" label="保单号" min-width="135">
          <template #default="{ row }"><span class="mono">{{ row.policyNo }}</span></template>
        </el-table-column>
        <el-table-column label="投保人 / 险种" min-width="195">
          <template #default="{ row }">
            <div class="policy-main">{{ row.holderName }}</div>
            <div class="muted" style="font-size:11px">{{ row.productName }} · {{ row.insuranceType || '其他' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="含税保费" width="115" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.premiumAmount) }}</span></template>
        </el-table-column>
        <el-table-column label="税率" width="75" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.exemptFlag === 1" type="success" effect="light">免税</el-tag>
            <span v-else>{{ (Number(row.taxRate) * 100).toFixed(0) }}%</span>
          </template>
        </el-table-column>
        <el-table-column label="税额" width="105" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.taxAmount) }}</span></template>
        </el-table-column>
        <el-table-column prop="taxPeriod" label="税期" width="80" align="center" />
        <el-table-column prop="issueDate" label="出单日" width="110" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : row.status === 3 ? 'info' : 'warning'" effect="light">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" v-perm="'vat:output:invoice'" link type="primary"
                       @click="issue(row)">开票</el-button>
            <el-button v-if="row.status === 2" link type="primary" @click="$router.push('/output/invoices')">
              查看发票
            </el-button>
            <span v-if="row.status === 3" class="muted" style="font-size:12px">已红冲</span>
          </template>
        </el-table-column>
        <template #empty><el-empty description="暂无保单" :image-size="90" /></template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="新增保单" width="680px" destroy-on-close>
      <el-form label-width="96px">
        <div class="form-grid">
          <el-form-item label="投保人" required>
            <el-input v-model="form.holderName" placeholder="投保人名称" />
          </el-form-item>
          <el-form-item label="险种" required>
            <el-input v-model="form.productName" placeholder="如：商业车险" />
          </el-form-item>
          <el-form-item label="险种类型">
            <el-select v-model="form.insuranceType" style="width:100%">
              <el-option v-for="t in insuranceTypes" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
          <el-form-item label="纳税主体">
            <el-select v-model="form.orgId" style="width:100%">
              <el-option v-for="o in orgs" :key="o.id" :label="o.name" :value="o.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="含税保费" required>
            <el-input-number v-model="form.premiumAmount" :min="0.01" :precision="2" :controls="false"
                             style="width:100%" @change="calcPreview" />
          </el-form-item>
          <el-form-item label="税率">
            <el-select v-model="form.taxRate" :disabled="form.exemptFlag === 1" style="width:100%" @change="calcPreview">
              <el-option v-for="r in rates" :key="r.id" :label="`${r.name} ${(Number(r.rate) * 100).toFixed(0)}%`"
                         :value="Number(r.rate)" />
            </el-select>
          </el-form-item>
          <el-form-item label="免税业务">
            <el-switch v-model="form.exemptFlag" :active-value="1" :inactive-value="0" @change="calcPreview" />
            <span class="muted" style="margin-left:10px;font-size:11.5px">农险、出口货物保险等</span>
          </el-form-item>
          <el-form-item label="出单日期">
            <el-date-picker v-model="form.issueDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
          </el-form-item>
          <el-form-item label="所属税期">
            <el-date-picker v-model="form.taxPeriod" type="month" value-format="YYYY-MM" style="width:100%" />
          </el-form-item>
        </div>
        <el-form-item label="备注">
          <el-input v-model="form.remark" maxlength="255" />
        </el-form-item>
        <div class="preview-box">
          <div>
            <span>不含税金额</span>
            <strong class="money">¥ {{ money(preview.net) }}</strong>
          </div>
          <div>
            <span>税额</span>
            <strong class="money">¥ {{ money(preview.tax) }}</strong>
          </div>
          <div>
            <span>价税合计</span>
            <strong class="money">¥ {{ money(form.premiumAmount) }}</strong>
          </div>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { configApi, outputApi } from '@/api'
import { money } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const orgs = ref<any[]>([])
const rates = ref<any[]>([])
const dialogVisible = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', status: undefined as any, taxPeriod: '' })
const form = reactive<any>({})
const insuranceTypes = ['车险', '企财险', '责任险', '货运险', '农险', '出口险', '意外险', '其他']

const preview = computed(() => {
  const totalAmount = Number(form.premiumAmount || 0)
  const rate = form.exemptFlag === 1 ? 0 : Number(form.taxRate || 0)
  if (!totalAmount) return { net: 0, tax: 0 }
  if (rate <= 0) return { net: totalAmount, tax: 0 }
  const net = Math.round((totalAmount / (1 + rate)) * 100) / 100
  return { net, tax: Math.round((totalAmount - net) * 100) / 100 }
})

function statusText(status: number) {
  return status === 2 ? '已开票' : status === 3 ? '已红冲' : '待开票'
}

async function load() {
  loading.value = true
  try {
    const res: any = await outputApi.policies({ ...query })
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

async function openCreate() {
  const now = new Date()
  const period = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
  Object.assign(form, {
    holderName: '', productName: '', insuranceType: '车险', orgId: orgs.value[0]?.id || 1,
    premiumAmount: 10000, taxRate: 0.06, exemptFlag: 0, issueDate: now.toISOString().slice(0, 10),
    taxPeriod: period, remark: ''
  })
  dialogVisible.value = true
}

function calcPreview() {
  if (form.exemptFlag === 1) form.taxRate = 0
}

async function save() {
  if (!form.holderName || !form.productName) {
    ElMessage.warning('请填写投保人与险种')
    return
  }
  if (!form.premiumAmount || form.premiumAmount <= 0) {
    ElMessage.warning('保费必须大于 0')
    return
  }
  saving.value = true
  try {
    await outputApi.createPolicy({ ...form })
    ElMessage.success('保单已创建')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function issue(row: any) {
  await ElMessageBox.confirm(`确认为保单「${row.policyNo}」开具发票吗？`, '开具发票', { type: 'warning' })
  const res: any = await outputApi.issueInvoice(row.id)
  ElMessage.success(`开票成功：${res.data.invoiceNo}`)
  load()
}

onMounted(async () => {
  const [orgRes, rateRes]: any[] = await Promise.all([configApi.orgs(), configApi.rates()])
  orgs.value = orgRes.data || []
  rates.value = (rateRes.data || []).filter((r: any) => r.status === 1)
  load()
})
</script>

<style scoped>
.policy-main {
  font-size: 13px;
  font-weight: 650;
  color: var(--ink-2);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.preview-box {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-top: 6px;
  padding: 14px 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #eff6ff, #f0fdfa);
  border: 1px solid #dbeafe;
}

.preview-box span {
  display: block;
  font-size: 11px;
  color: var(--muted);
  margin-bottom: 5px;
}

.preview-box strong {
  font-size: 16px;
  color: var(--ink);
}

.spacer {
  flex: 1;
}
</style>