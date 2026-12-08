<template>
  <div class="page dashboard" v-loading="loading">
    <div class="dash-toolbar">
      <div>
        <span class="period-label">税期</span>
        <el-date-picker v-model="period" type="month" value-format="YYYY-MM" :clearable="false"
                        style="width: 150px" @change="load" />
      </div>
      <div class="dash-hint">
        <el-icon><InfoFilled /></el-icon>
        数据来自销项发票、认证进项与转出台账，申报表生成后以申报结果为准
      </div>
    </div>

    <div class="kpi-grid">
      <div class="kpi-card" style="--glow: radial-gradient(circle, rgba(37, 99, 235, 0.14), transparent 68%); --tone: linear-gradient(135deg, #2563eb, #1d4ed8);">
        <div class="kpi-icon"><el-icon :size="19"><Tickets /></el-icon></div>
        <div class="kpi-label">本期销项税额</div>
        <div class="kpi-value money">¥ {{ money(kpi.outputTax) }}</div>
        <div class="kpi-foot">有效销项发票 {{ kpi.invoiceTotal || 0 }} 张</div>
      </div>
      <div class="kpi-card" style="--glow: radial-gradient(circle, rgba(13, 148, 136, 0.14), transparent 68%); --tone: linear-gradient(135deg, #0d9488, #0f766e);">
        <div class="kpi-icon"><el-icon :size="19"><Collection /></el-icon></div>
        <div class="kpi-label">本期进项税额</div>
        <div class="kpi-value money">¥ {{ money(kpi.inputTax) }}</div>
        <div class="kpi-foot">待认证 {{ kpi.pendingInputs || 0 }} 张 · 异常 {{ kpi.abnormalInputs || 0 }} 张</div>
      </div>
      <div class="kpi-card" style="--glow: radial-gradient(circle, rgba(217, 119, 6, 0.14), transparent 68%); --tone: linear-gradient(135deg, #d97706, #b45309);">
        <div class="kpi-icon"><el-icon :size="19"><RefreshLeft /></el-icon></div>
        <div class="kpi-label">本期进项转出</div>
        <div class="kpi-value money">¥ {{ money(kpi.transferOut) }}</div>
        <div class="kpi-foot">费控、收付费与手工调整合计</div>
      </div>
      <div class="kpi-card" style="--glow: radial-gradient(circle, rgba(16, 185, 129, 0.14), transparent 68%); --tone: linear-gradient(135deg, #10b981, #059669);">
        <div class="kpi-icon"><el-icon :size="19"><Wallet /></el-icon></div>
        <div class="kpi-label">本期应纳税额</div>
        <div class="kpi-value money">¥ {{ money(kpi.payableTax) }}</div>
        <div class="kpi-foot">申报状态：{{ returnStatusText }}</div>
      </div>
    </div>

    <div class="mini-grid">
      <div class="mini-stat">
        <div>
          <div class="label">待开票保单</div>
          <div class="value">{{ kpi.pendingPolicies || 0 }}</div>
        </div>
        <span class="tag-soft">销项</span>
      </div>
      <div class="mini-stat">
        <div>
          <div class="label">待认证进项</div>
          <div class="value">{{ kpi.pendingInputs || 0 }}</div>
        </div>
        <span class="tag-soft">进项</span>
      </div>
      <div class="mini-stat">
        <div>
          <div class="label">异常发票</div>
          <div class="value">{{ kpi.abnormalInputs || 0 }}</div>
        </div>
        <span class="tag-soft" style="background:#fef2f2;color:#b91c1c">风险</span>
      </div>
      <div class="mini-stat">
        <div>
          <div class="label">待处理申报</div>
          <div class="value">{{ kpi.pendingReturns || 0 }}</div>
        </div>
        <span class="tag-soft" style="background:#fffbeb;color:#b45309">申报</span>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card card-pad">
        <div class="section-title">
          <h3>近 6 个月税负趋势</h3>
          <span class="sub">销项 / 进项 / 应纳税额 · 元</span>
        </div>
        <BaseChart :option="trendOption" height="300px" />
      </div>
      <div class="card card-pad">
        <div class="section-title">
          <h3>进项转出来源</h3>
          <span class="sub">当期 · 元</span>
        </div>
        <BaseChart :option="sourceOption" height="300px" />
      </div>
    </div>

    <div class="chart-grid equal">
      <div class="card card-pad">
        <div class="section-title">
          <h3>进项结构</h3>
          <span class="sub">按费用类别 · 元</span>
        </div>
        <BaseChart :option="categoryOption" height="270px" />
      </div>
      <div class="card card-pad">
        <div class="section-title">
          <h3>销项发票状态</h3>
          <span class="sub">当期发票池</span>
        </div>
        <BaseChart :option="invoiceOption" height="270px" />
      </div>
    </div>

    <div class="card card-pad">
      <div class="section-title">
        <h3>最近接口调用</h3>
        <el-button link type="primary" @click="$router.push('/tax-bureau')">税局通道</el-button>
      </div>
      <div v-if="recentLogs.length" class="log-list">
        <div v-for="log in recentLogs" :key="log.id" class="log-row">
          <span class="log-channel" :class="'ch-' + log.channel">{{ channelLabel(log.channel) }}</span>
          <span class="log-action">{{ actionLabel(log.action) }}</span>
          <span class="log-external">{{ log.externalId || '—' }}</span>
          <span class="log-status" :class="log.status === 'SUCCESS' ? 'ok' : log.status === 'PARTIAL' ? 'warn' : 'bad'">
            {{ log.status }}
          </span>
          <span class="log-time">{{ relative(log.createTime) }}</span>
        </div>
      </div>
      <el-empty v-else description="暂无接口调用" :image-size="80" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { dashboardApi } from '@/api'
import BaseChart from '@/components/BaseChart.vue'
import { money, monthLabel, relative, wan } from '@/utils/format'

const loading = ref(false)
const period = ref(new Date().toISOString().slice(0, 7))
const kpi = ref<any>({})
const trend = ref<any[]>([])
const transferSource = ref<any[]>([])
const inputCategory = ref<any[]>([])
const invoiceStatus = ref<any[]>([])
const recentLogs = ref<any[]>([])

const palette = ['#2563eb', '#0d9488', '#d97706', '#10b981', '#8b5cf6', '#f43f5e', '#0ea5e9', '#64748b']

const returnStatusText = computed(() => {
  const s = kpi.value.returnStatus
  if (s === 2) return '已生成，待提交'
  if (s === 3) return '已申报，待缴款'
  if (s === 4) return '已缴款'
  if (s === 5) return '申报失败'
  return '未生成'
})

const trendOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    formatter: (items: any[]) => {
      const row = items[0]
      return `${row.axisValue}<br/>` + items.map((i: any) =>
        `${i.marker}${i.seriesName}：¥ ${money(i.value)}`).join('<br/>')
    }
  },
  legend: { top: 0, right: 0, itemWidth: 10, itemHeight: 10, textStyle: { color: '#64748b', fontSize: 11 } },
  grid: { left: 8, right: 8, top: 36, bottom: 4, containLabel: true },
  xAxis: {
    type: 'category',
    data: trend.value.map((r) => monthLabel(r.period)),
    axisTick: { show: false },
    axisLine: { lineStyle: { color: '#e2e8f0' } },
    axisLabel: { color: '#94a3b8', fontSize: 11 }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#f1f5f9' } },
    axisLabel: { color: '#94a3b8', fontSize: 11, formatter: (v: number) => wan(v) }
  },
  series: [
    {
      name: '销项税额', type: 'bar', barWidth: 14, itemStyle: { borderRadius: [6, 6, 0, 0], color: '#2563eb' },
      data: trend.value.map((r) => Number(r.outputTax || 0))
    },
    {
      name: '进项税额', type: 'bar', barWidth: 14, itemStyle: { borderRadius: [6, 6, 0, 0], color: '#0d9488' },
      data: trend.value.map((r) => Number(r.inputTax || 0))
    },
    {
      name: '应纳税额', type: 'line', smooth: true, symbolSize: 6,
      lineStyle: { color: '#d97706', width: 2.5 }, itemStyle: { color: '#d97706' },
      data: trend.value.map((r) => Number(r.payableTax || 0))
    }
  ]
}))

const sourceOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: (p: any) => `${p.name}<br/>¥ ${money(p.value)} · ${p.percent}%` },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { color: '#64748b', fontSize: 11 } },
  series: [{
    type: 'pie',
    radius: ['48%', '70%'],
    center: ['50%', '44%'],
    avoidLabelOverlap: true,
    itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
    label: { show: false },
    data: transferSource.value.map((r, i) => ({
      name: r.name, value: Number(r.amount || 0), itemStyle: { color: palette[i % palette.length] }
    }))
  }]
}))

const categoryOption = computed(() => {
  const rows = [...inputCategory.value].sort((a, b) => Number(b.amount) - Number(a.amount))
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, formatter: (items: any[]) => `${items[0].axisValue}<br/>¥ ${money(items[0].value)}` },
    grid: { left: 8, right: 18, top: 8, bottom: 4, containLabel: true },
    xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#94a3b8', fontSize: 11 } },
    yAxis: {
      type: 'category', inverse: true,
      data: rows.map((r) => r.category),
      axisTick: { show: false }, axisLine: { show: false },
      axisLabel: { color: '#475569', fontSize: 11.5 }
    },
    series: [{
      type: 'bar', barWidth: 16,
      itemStyle: { borderRadius: [0, 8, 8, 0], color: '#0d9488' },
      label: { show: true, position: 'right', color: '#64748b', fontSize: 10.5, formatter: (p: any) => '¥' + money(p.value) },
      data: rows.map((r) => Number(r.amount || 0))
    }]
  }
})

const invoiceOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: (p: any) => `${p.name}<br/>${p.value} 张 · ${p.percent}%` },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { color: '#64748b', fontSize: 11 } },
  series: [{
    type: 'pie',
    radius: ['46%', '68%'],
    center: ['50%', '44%'],
    itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
    label: { show: false },
    data: invoiceStatus.value.map((r, i) => ({
      name: r.name, value: Number(r.value || 0), itemStyle: { color: palette[i % palette.length] }
    }))
  }]
}))

function channelLabel(channel: string) {
  return channel === 'TAX_BUREAU' ? '税局' : channel === 'FEE_CONTROL' ? '费控' : channel === 'PAYMENT' ? '收付费' : channel
}

function actionLabel(action: string) {
  const map: Record<string, string> = {
    ISSUE_INVOICE: '开具发票',
    VERIFY_INVOICE: '发票查验',
    SUBMIT_RETURN: '提交申报',
    PAY_TAX: '申报缴款',
    INPUT_TRANSFER: '进项转出',
    UNDIVIDED_TRANSFER: '比例转出'
  }
  return map[action] || action || '—'
}

async function load() {
  loading.value = true
  try {
    const res: any = await dashboardApi.overview(period.value)
    kpi.value = res.data.kpi || {}
    trend.value = res.data.trend || []
    transferSource.value = res.data.transferSource || []
    inputCategory.value = res.data.inputCategory || []
    invoiceStatus.value = res.data.invoiceStatus || []
    recentLogs.value = res.data.recentLogs || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.dash-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 14px;
  padding: 0 4px;
}

.period-label {
  margin-right: 8px;
  font-size: 12px;
  color: var(--muted);
}

.dash-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11.5px;
  color: var(--muted-2);
}

.card-pad {
  padding: 20px;
}

.log-list {
  display: flex;
  flex-direction: column;
}

.log-row {
  display: grid;
  grid-template-columns: 70px 110px 1fr 80px 80px;
  align-items: center;
  gap: 10px;
  padding: 10px 2px;
  border-bottom: 1px dashed var(--line);
  font-size: 12px;
}

.log-row:last-child {
  border-bottom: none;
}

.log-channel {
  display: inline-flex;
  justify-content: center;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 10.5px;
  font-weight: 650;
}

.ch-TAX_BUREAU {
  background: #eff6ff;
  color: #1d4ed8;
}

.ch-FEE_CONTROL {
  background: #f0fdfa;
  color: #0f766e;
}

.ch-PAYMENT {
  background: #ecfdf5;
  color: #047857;
}

.log-action {
  color: var(--ink-2);
  font-weight: 550;
}

.log-external {
  color: var(--muted-2);
  font-family: 'JetBrains Mono', Consolas, monospace;
  font-size: 11px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.log-status {
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.4px;
}

.log-status.ok { color: #059669; }
.log-status.warn { color: #d97706; }
.log-status.bad { color: #dc2626; }

.log-time {
  text-align: right;
  color: var(--muted-2);
  font-size: 11px;
}

@media (max-width: 900px) {
  .dash-hint { display: none; }
  .log-row { grid-template-columns: 60px 1fr 70px; }
  .log-external, .log-time { display: none; }
}
</style>