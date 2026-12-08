<template>
  <div class="page" v-loading="loading">
    <div class="recon-head">
      <div>
        <div class="recon-kicker">THREE-WAY RECONCILIATION</div>
        <div class="recon-title">销项 · 进项 · 转出 · 申报表</div>
      </div>
      <div class="recon-actions">
        <el-date-picker v-model="period" type="month" value-format="YYYY-MM" :clearable="false" style="width:150px" />
        <el-button type="primary" @click="load">查询</el-button>
      </div>
    </div>

    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">销项税额</div>
        <div class="kpi-value money">¥ {{ money(data.outputTax) }}</div>
        <div class="kpi-foot">来自销项发票</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">进项税额</div>
        <div class="kpi-value money">¥ {{ money(data.inputTax) }}</div>
        <div class="kpi-foot">来自已认证进项</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">进项转出</div>
        <div class="kpi-value money">¥ {{ money(data.transferOut) }}</div>
        <div class="kpi-foot">费控 + 收付费 + 手工</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">申报应纳税额</div>
        <div class="kpi-value money">¥ {{ money(data.returnPayable) }}</div>
        <div class="kpi-foot">申报表未生成时显示 0</div>
      </div>
    </div>

    <div class="chart-grid equal">
      <div class="card card-pad">
        <div class="section-title">
          <h3>转出来源拆分</h3>
          <span class="sub">当期 · 元</span>
        </div>
        <BaseChart :option="sourceOption" height="270px" />
      </div>
      <div class="card card-pad">
        <div class="section-title">
          <h3>对账结论</h3>
          <span class="sub">差异容差 0.01 元</span>
        </div>
        <div class="recon-verdict" :class="data.status === 'OK' ? 'ok' : 'diff'">
          <el-icon :size="28"><CircleCheckFilled v-if="data.status === 'OK'" /><WarningFilled v-else /></el-icon>
          <div>
            <div class="verdict-title">{{ data.status === 'OK' ? '三方勾稽一致' : '存在待确认差异' }}</div>
            <div class="verdict-desc">
              {{ data.status === 'OK' ? '销项、进项、转出与申报表数据一致' : '请检查未生成申报表或转出数据是否重复' }}
            </div>
          </div>
        </div>
        <div class="source-mini">
          <div><span>费控</span><strong class="money">¥ {{ money(data.feeTransfer) }}</strong></div>
          <div><span>收付费</span><strong class="money">¥ {{ money(data.paymentTransfer) }}</strong></div>
          <div><span>手工</span><strong class="money">¥ {{ money(data.manualTransfer) }}</strong></div>
        </div>
      </div>
    </div>

    <div class="table-card">
      <div class="section-title">
        <h3>勾稽明细</h3>
        <span class="sub">期望值来自发票与台账，实际值来自申报表</span>
      </div>
      <el-table :data="data.checks || []">
        <el-table-column prop="name" label="对账项目" min-width="160" />
        <el-table-column label="期望值" width="150" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.expected) }}</span></template>
        </el-table-column>
        <el-table-column label="申报表实际值" width="150" align="right">
          <template #default="{ row }">
            <span v-if="row.actual === null || row.actual === undefined" class="muted">未生成</span>
            <span v-else class="money">¥ {{ money(row.actual) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="差异" width="140" align="right">
          <template #default="{ row }">
            <span v-if="row.diff === null || row.diff === undefined" class="muted">—</span>
            <span v-else :class="Math.abs(Number(row.diff)) <= 0.01 ? 'diff-ok' : 'diff-bad'">
              {{ Number(row.diff) >= 0 ? '+' : '' }}{{ money(row.diff) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="结论" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'OK' ? 'success' : row.status === 'DIFF' ? 'danger' : 'info'" effect="light">
              {{ row.status === 'OK' ? '一致' : row.status === 'DIFF' ? '差异' : '待生成' }}
            </el-tag>
          </template>
        </el-table-column>
        <template #empty><el-empty description="暂无对账数据" :image-size="90" /></template>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { filingApi } from '@/api'
import BaseChart from '@/components/BaseChart.vue'
import { money } from '@/utils/format'

const loading = ref(false)
const period = ref(new Date().toISOString().slice(0, 7))
const data = ref<any>({ checks: [] })

const sourceOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: (p: any) => `${p.name}<br/>¥ ${money(p.value)} · ${p.percent}%` },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { color: '#64748b', fontSize: 11 } },
  series: [{
    type: 'pie',
    radius: ['46%', '68%'],
    center: ['50%', '44%'],
    itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
    label: { show: false },
    data: [
      { name: '费控', value: Number(data.value.feeTransfer || 0), itemStyle: { color: '#2563eb' } },
      { name: '收付费', value: Number(data.value.paymentTransfer || 0), itemStyle: { color: '#0d9488' } },
      { name: '手工', value: Number(data.value.manualTransfer || 0), itemStyle: { color: '#d97706' } }
    ]
  }]
}))

async function load() {
  loading.value = true
  try {
    const res: any = await filingApi.recon(period.value)
    data.value = res.data || { checks: [] }
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.recon-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 0 4px;
}

.recon-kicker {
  font-size: 10px;
  letter-spacing: 3px;
  color: #94a3b8;
}

.recon-title {
  margin-top: 6px;
  font-size: 20px;
  font-weight: 760;
  color: var(--ink);
}

.recon-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-pad {
  padding: 20px;
}

.recon-verdict {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px;
  border-radius: 14px;
  margin-bottom: 14px;
}

.recon-verdict.ok {
  background: #ecfdf5;
  color: #047857;
  border: 1px solid #a7f3d0;
}

.recon-verdict.diff {
  background: #fff7ed;
  color: #b45309;
  border: 1px solid #fed7aa;
}

.verdict-title {
  font-size: 15px;
  font-weight: 750;
}

.verdict-desc {
  margin-top: 4px;
  font-size: 11.5px;
  opacity: 0.85;
}

.source-mini {
  display: grid;
  gap: 10px;
}

.source-mini div {
  display: flex;
  justify-content: space-between;
  padding: 10px 14px;
  border-radius: 10px;
  background: #fbfcff;
  border: 1px solid var(--line);
  font-size: 12.5px;
}

.source-mini span {
  color: var(--muted);
}
</style>