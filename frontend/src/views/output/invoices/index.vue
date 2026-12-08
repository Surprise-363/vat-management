<template>
  <div class="page">
    <div class="table-card">
      <div class="filter-bar">
        <el-input v-model="query.keyword" placeholder="发票号 / 购买方" clearable style="width: 230px"
                  @keyup.enter="search" @clear="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="query.invoiceType" placeholder="发票类型" clearable style="width: 130px" @change="search">
          <el-option label="蓝票" value="BLUE" />
          <el-option label="红票" value="RED" />
          <el-option label="免税票" value="EXEMPT" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="search">
          <el-option label="开票中" :value="1" />
          <el-option label="已开具" :value="2" />
          <el-option label="已红冲" :value="3" />
          <el-option label="开票失败" :value="4" />
        </el-select>
        <el-date-picker v-model="query.taxPeriod" type="month" value-format="YYYY-MM" placeholder="所属税期"
                        clearable style="width: 150px" @change="search" />
        <el-button type="primary" plain @click="search">查询</el-button>
        <span class="spacer"></span>
        <span class="muted" style="font-size:12px">红冲需关联原蓝票，金额自动取负</span>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="发票号码" min-width="180">
          <template #default="{ row }">
            <div class="mono" style="font-weight:650;color:#1e293b">{{ row.invoiceNo }}</div>
            <div class="muted" style="font-size:10.5px">{{ row.invoiceCode || '—' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="buyerName" label="购买方" min-width="190" show-overflow-tooltip />
        <el-table-column label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.invoiceType === 'RED' ? 'danger' : row.invoiceType === 'EXEMPT' ? 'success' : 'primary'"
                    effect="light">
              {{ typeText(row.invoiceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.amount) }}</span></template>
        </el-table-column>
        <el-table-column label="税额" width="110" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.taxAmount) }}</span></template>
        </el-table-column>
        <el-table-column label="价税合计" width="125" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.totalAmount) }}</span></template>
        </el-table-column>
        <el-table-column prop="taxPeriod" label="税期" width="90" align="center" />
        <el-table-column label="状态" width="95" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : row.status === 4 ? 'danger' : row.status === 3 ? 'info' : 'warning'"
                    effect="light">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开具时间" width="150">
          <template #default="{ row }"><span class="muted">{{ dt(row.issuedAt) }}</span></template>
        </el-table-column>
        <el-table-column label="税局回执" min-width="150">
          <template #default="{ row }">
            <span class="mono" style="font-size:11px;color:#64748b">{{ row.taxBureauSerial || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 2 && row.invoiceType !== 'RED'" v-perm="'vat:output:red'"
                       link type="danger" @click="openRed(row)">红冲</el-button>
            <span v-else class="muted" style="font-size:12px">—</span>
          </template>
        </el-table-column>
        <template #empty><el-empty description="暂无销项发票" :image-size="90" /></template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="redVisible" title="发票红冲" width="480px" destroy-on-close>
      <div class="red-target">
        <div><span>原发票</span><strong class="mono">{{ redRow?.invoiceNo }}</strong></div>
        <div><span>购买方</span><strong>{{ redRow?.buyerName }}</strong></div>
        <div><span>原税额</span><strong class="money">¥ {{ money(redRow?.taxAmount) }}</strong></div>
      </div>
      <el-form label-width="86px" style="margin-top:16px">
        <el-form-item label="红冲原因" required>
          <el-input v-model="redReason" type="textarea" :rows="3" maxlength="200" show-word-limit
                    placeholder="如：客户退保、批改冲减保费、开票信息有误" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="redVisible = false">取消</el-button>
        <el-button type="danger" :loading="saving" @click="confirmRed">确认红冲</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { outputApi } from '@/api'
import { dt, money } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '', invoiceType: '', status: undefined as any, taxPeriod: '' })
const redVisible = ref(false)
const redRow = ref<any>(null)
const redReason = ref('')

function typeText(type: string) {
  return type === 'RED' ? '红字' : type === 'EXEMPT' ? '免税' : '蓝票'
}

function statusText(status: number) {
  return status === 2 ? '已开具' : status === 3 ? '已红冲' : status === 4 ? '开票失败' : '开票中'
}

async function load() {
  loading.value = true
  try {
    const res: any = await outputApi.invoices({ ...query })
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

function openRed(row: any) {
  redRow.value = row
  redReason.value = ''
  redVisible.value = true
}

async function confirmRed() {
  if (!redReason.value.trim()) {
    ElMessage.warning('请填写红冲原因')
    return
  }
  saving.value = true
  try {
    const res: any = await outputApi.redInvoice(redRow.value.id, redReason.value.trim())
    ElMessage.success(`红冲成功：${res.data.invoiceNo}`)
    redVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.spacer {
  flex: 1;
}

.red-target {
  display: grid;
  gap: 10px;
  padding: 14px 16px;
  border-radius: 12px;
  background: #fff7f7;
  border: 1px solid #fecaca;
}

.red-target div {
  display: flex;
  justify-content: space-between;
  font-size: 12.5px;
}

.red-target span {
  color: var(--muted);
}

.red-target strong {
  color: #991b1b;
}
</style>