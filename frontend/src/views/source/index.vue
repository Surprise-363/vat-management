<template>
  <div class="page" v-loading="loading">
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">待转换源事件</div>
        <div class="kpi-value">{{ stats.received }}</div>
        <div class="kpi-foot">核心/收付费/理赔/佣金事件</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">已转换</div>
        <div class="kpi-value">{{ stats.transformed }}</div>
        <div class="kpi-foot">已生成保单、进项票或开票请求</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">转换异常</div>
        <div class="kpi-value" :style="{ color: stats.error ? '#dc2626' : '' }">{{ stats.error }}</div>
        <div class="kpi-foot">可重试后再次转换</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">待开票请求</div>
        <div class="kpi-value">{{ stats.pendingRequests }}</div>
        <div class="kpi-foot">批量开票作业可处理</div>
      </div>
    </div>

    <el-alert type="info" :closable="false" show-icon
              title="生产环境由核心业务、收付费、理赔、佣金等系统通过 API/文件推送事件；系统先落 staging，再由批处理转换，避免直接写业务表。"
              style="margin-bottom:16px" />

    <div class="table-card">
      <div class="filter-bar">
        <el-input v-model="eventQuery.keyword" placeholder="业务号 / 保单号 / 交易对手" clearable style="width:250px"
                  @keyup.enter="load" @clear="load">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="eventQuery.eventType" placeholder="事件类型" clearable style="width:180px" @change="load">
          <el-option v-for="t in eventTypes" :key="t.value" :label="t.label" :value="t.value" />
        </el-select>
        <el-select v-model="eventQuery.status" placeholder="状态" clearable style="width:130px" @change="load">
          <el-option label="待转换" value="RECEIVED" />
          <el-option label="已转换" value="TRANSFORMED" />
          <el-option label="转换失败" value="ERROR" />
          <el-option label="已忽略" value="IGNORED" />
        </el-select>
        <el-button type="primary" plain @click="load">查询</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'vat:source:import'" @click="simulate">
          <el-icon><Plus /></el-icon> 模拟接入
        </el-button>
        <el-button v-perm="'vat:source:transform'" type="primary" :loading="transforming" @click="transform">
          <el-icon><MagicStick /></el-icon> 转换待处理
        </el-button>
      </div>

      <el-tabs v-model="tab">
        <el-tab-pane label="源事件" name="events">
          <el-table :data="events">
            <el-table-column label="事件类型" width="150">
              <template #default="{ row }">
                <el-tag effect="light" :type="eventTypeTag(row.eventType)">{{ eventTypeText(row.eventType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="来源 / 业务号" min-width="190">
              <template #default="{ row }">
                <div class="mono" style="font-size:12px;font-weight:650;color:#334155">{{ row.businessNo || '—' }}</div>
                <div class="muted" style="font-size:10.5px">{{ row.sourceSystem }} · {{ row.sourceEventId }}</div>
              </template>
            </el-table-column>
            <el-table-column label="交易对手 / 保单" min-width="190">
              <template #default="{ row }">
                <div style="font-size:12.5px;color:#334155">{{ row.partyName || '—' }}</div>
                <div class="muted" style="font-size:10.5px">{{ row.policyNo || row.category || '—' }}</div>
              </template>
            </el-table-column>
            <el-table-column label="金额 / 税额" width="140" align="right">
              <template #default="{ row }">
                <div class="money" style="font-size:12.5px">¥ {{ money(row.amount) }}</div>
                <div class="muted money" style="font-size:10.5px">税 {{ money(row.taxAmount) }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="taxPeriod" label="税期" width="85" align="center" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="eventStatusType(row.status)" effect="light">{{ eventStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="错误信息" min-width="180" show-overflow-tooltip>
              <template #default="{ row }"><span class="diff-bad" style="font-size:11.5px">{{ row.errorMsg || '—' }}</span></template>
            </el-table-column>
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 'ERROR'" v-perm="'vat:source:transform'" link type="warning"
                           @click="retryEvent(row)">重试</el-button>
                <span v-else class="muted" style="font-size:12px">—</span>
              </template>
            </el-table-column>
            <template #empty><el-empty description="暂无源事件" :image-size="90" /></template>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="开票请求" name="requests">
          <div class="filter-bar" style="margin-top:8px">
            <el-select v-model="requestQuery.status" placeholder="状态" clearable style="width:130px" @change="load">
              <el-option label="待开票" value="PENDING" />
              <el-option label="处理中" value="PROCESSING" />
              <el-option label="已开票" value="ISSUED" />
              <el-option label="失败" value="FAILED" />
            </el-select>
            <span class="spacer"></span>
            <el-button v-perm="'vat:source:transform'" type="primary" @click="processRequests">
              <el-icon><Tickets /></el-icon> 处理待开票
            </el-button>
          </div>
          <el-table :data="requests">
            <el-table-column prop="requestNo" label="请求号" min-width="170">
              <template #default="{ row }"><span class="mono" style="font-size:11.5px">{{ row.requestNo }}</span></template>
            </el-table-column>
            <el-table-column label="类型" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.requestType === 'SALES' ? 'primary' : 'danger'" effect="light">
                  {{ row.requestType === 'SALES' ? '蓝票' : '红冲' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="buyerName" label="购买方" min-width="190" show-overflow-tooltip />
            <el-table-column label="价税合计" width="130" align="right">
              <template #default="{ row }"><span class="money">¥ {{ money(row.totalAmount) }}</span></template>
            </el-table-column>
            <el-table-column label="税额" width="115" align="right">
              <template #default="{ row }"><span class="money">¥ {{ money(row.taxAmount) }}</span></template>
            </el-table-column>
            <el-table-column prop="taxPeriod" label="税期" width="85" align="center" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="requestStatusType(row.status)" effect="light">{{ requestStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="错误信息" min-width="180" show-overflow-tooltip>
              <template #default="{ row }"><span class="diff-bad" style="font-size:11.5px">{{ row.errorMsg || '—' }}</span></template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 'FAILED'" v-perm="'vat:source:transform'" link type="warning"
                           @click="retryRequest(row)">重试</el-button>
                <span v-else class="muted" style="font-size:12px">—</span>
              </template>
            </el-table-column>
            <template #empty><el-empty description="暂无开票请求" :image-size="90" /></template>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { sourceApi } from '@/api'
import { money } from '@/utils/format'

const loading = ref(false)
const transforming = ref(false)
const tab = ref('events')
const events = ref<any[]>([])
const requests = ref<any[]>([])
const eventQuery = reactive({ keyword: '', eventType: '', status: '' })
const requestQuery = reactive({ status: '' })

const eventTypes = [
  { value: 'POLICY_NEW', label: '新保单' },
  { value: 'POLICY_ENDORSE', label: '批改' },
  { value: 'POLICY_CANCEL', label: '退保' },
  { value: 'PREMIUM_RECEIPT', label: '保费实收' },
  { value: 'CLAIM_PAYMENT', label: '赔款支付' },
  { value: 'COMMISSION_SETTLEMENT', label: '手续费结算' }
]

const stats = computed(() => ({
  received: events.value.filter((e) => e.status === 'RECEIVED').length,
  transformed: events.value.filter((e) => e.status === 'TRANSFORMED').length,
  error: events.value.filter((e) => e.status === 'ERROR').length,
  pendingRequests: requests.value.filter((r) => r.status === 'PENDING').length
}))

function eventTypeText(type: string) {
  return eventTypes.find((t) => t.value === type)?.label || type
}

function eventTypeTag(type: string) {
  if (type === 'POLICY_NEW' || type === 'POLICY_ENDORSE') return 'primary'
  if (type === 'PREMIUM_RECEIPT') return 'success'
  if (type === 'CLAIM_PAYMENT') return 'warning'
  return 'info'
}

function eventStatusText(status: string) {
  return status === 'TRANSFORMED' ? '已转换' : status === 'ERROR' ? '转换失败' : status === 'IGNORED' ? '已忽略' : '待转换'
}

function eventStatusType(status: string) {
  return status === 'TRANSFORMED' ? 'success' : status === 'ERROR' ? 'danger' : status === 'IGNORED' ? 'info' : 'warning'
}

function requestStatusText(status: string) {
  return status === 'ISSUED' ? '已开票' : status === 'FAILED' ? '失败' : status === 'PROCESSING' ? '处理中' : '待开票'
}

function requestStatusType(status: string) {
  return status === 'ISSUED' ? 'success' : status === 'FAILED' ? 'danger' : status === 'PROCESSING' ? 'primary' : 'warning'
}

async function load() {
  loading.value = true
  try {
    const [eventRes, requestRes]: any[] = await Promise.all([
      sourceApi.events({ ...eventQuery, page: 1, size: 200 }),
      sourceApi.requests({ ...requestQuery, page: 1, size: 200 })
    ])
    events.value = eventRes.data.records || []
    requests.value = requestRes.data.records || []
  } finally {
    loading.value = false
  }
}

async function simulate() {
  const res: any = await sourceApi.simulate()
  ElMessage.success(`已模拟接入 ${res.data.accepted} 条事件`)
  load()
}

async function transform() {
  await ElMessageBox.confirm('将把待转换事件写入保单、进项发票或开票请求，是否继续？', '转换源事件', { type: 'warning' })
  transforming.value = true
  try {
    const res: any = await sourceApi.transform(200)
    ElMessage.success(`转换完成：成功 ${res.data.success}，忽略 ${res.data.ignored}，失败 ${res.data.failed}`)
    load()
  } finally {
    transforming.value = false
  }
}

async function processRequests() {
  await ElMessageBox.confirm('将对待开票请求批量开具发票，是否继续？', '批量开票', { type: 'warning' })
  const res: any = await sourceApi.processRequests(100)
  ElMessage.success(`开票处理完成：成功 ${res.data.success}，失败 ${res.data.failed}`)
  load()
}

async function retryEvent(row: any) {
  await sourceApi.retryEvent(row.id)
  ElMessage.success('已重置为待转换')
  load()
}

async function retryRequest(row: any) {
  await sourceApi.retryRequest(row.id)
  ElMessage.success('已重置为待开票')
  load()
}

onMounted(load)
</script>

<style scoped>
.spacer {
  flex: 1;
}
</style>