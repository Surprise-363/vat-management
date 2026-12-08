<template>
  <div class="page" v-loading="loading">
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">作业总数</div>
        <div class="kpi-value">{{ jobs.length }}</div>
        <div class="kpi-foot">数据接入、开票、进项、申报、对账</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">已启用</div>
        <div class="kpi-value">{{ jobs.filter(j => j.enabled === 1).length }}</div>
        <div class="kpi-foot">启用后按 Cron 自动调度</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">运行中</div>
        <div class="kpi-value">{{ jobs.filter(j => j.status === 'RUNNING').length }}</div>
        <div class="kpi-foot">单实例互斥，防重复触发</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">最近失败</div>
        <div class="kpi-value" :style="{ color: failCount ? '#dc2626' : '' }">{{ failCount }}</div>
        <div class="kpi-foot">近 20 个实例中的失败数</div>
      </div>
    </div>

    <div class="table-card">
      <div class="filter-bar">
        <span class="muted" style="font-size:12px">作业默认停用，避免演示数据被自动处理；可手动运行或开启 Cron。</span>
        <span class="spacer"></span>
        <el-button @click="load">刷新</el-button>
      </div>
      <el-table :data="jobs">
        <el-table-column label="作业" min-width="200">
          <template #default="{ row }">
            <div class="job-name">{{ row.jobName }}</div>
            <div class="mono muted" style="font-size:10.5px">{{ row.jobCode }} · {{ row.jobGroup }}</div>
          </template>
        </el-table-column>
        <el-table-column label="Cron" width="120">
          <template #default="{ row }"><span class="mono" style="font-size:11px">{{ row.cronExpr || '—' }}</span></template>
        </el-table-column>
        <el-table-column label="启用" width="70" align="center">
          <template #default="{ row }">
            <el-switch :model-value="row.enabled === 1" :disabled="!canRun" @change="(v: boolean) => toggle(row, v)" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="jobStatusType(row.status)" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上次执行" width="140">
          <template #default="{ row }"><span class="muted">{{ dt(row.lastRunTime) }}</span></template>
        </el-table-column>
        <el-table-column label="结果" width="85" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.lastResult" :type="resultType(row.lastResult)" effect="light">{{ row.lastResult }}</el-tag>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="说明" min-width="180" show-overflow-tooltip>
          <template #default="{ row }"><span class="muted" style="font-size:11.5px">{{ row.lastMessage || '未执行' }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'vat:batch:run'" link type="primary" :loading="runningCode === row.jobCode"
                       @click="run(row)">运行</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="table-card" style="margin-top:16px">
      <div class="section-title">
        <h3>执行实例</h3>
        <span class="sub">最近 20 条</span>
      </div>
      <el-table :data="instances">
        <el-table-column prop="batchNo" label="批次号" min-width="170">
          <template #default="{ row }"><span class="mono" style="font-size:11.5px">{{ row.batchNo }}</span></template>
        </el-table-column>
        <el-table-column prop="jobCode" label="作业" width="170">
          <template #default="{ row }"><span class="mono" style="font-size:11px">{{ row.jobCode }}</span></template>
        </el-table-column>
        <el-table-column label="触发" width="80" align="center">
          <template #default="{ row }">{{ row.triggerType === 'CRON' ? '调度' : '手动' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="resultType(row.status)" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开始时间" width="150">
          <template #default="{ row }"><span class="muted">{{ dt(row.startTime) }}</span></template>
        </el-table-column>
        <el-table-column label="耗时" width="90" align="right">
          <template #default="{ row }"><span class="mono">{{ row.durationMs || 0 }}ms</span></template>
        </el-table-column>
        <el-table-column label="总数/成功/失败" width="150" align="center">
          <template #default="{ row }">
            <span class="mono">{{ row.totalCount }}/{{ row.successCount }}/{{ row.failCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="信息" min-width="220" show-overflow-tooltip>
          <template #default="{ row }"><span class="muted" style="font-size:11.5px">{{ row.message || '—' }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
        <template #empty><el-empty description="暂无执行实例" :image-size="90" /></template>
      </el-table>
    </div>

    <el-dialog v-model="detailVisible" title="批处理实例详情" width="760px" destroy-on-close>
      <div v-if="detail.instance" class="instance-head">
        <div><span>批次号</span><strong class="mono">{{ detail.instance.batchNo }}</strong></div>
        <div><span>作业</span><strong>{{ detail.instance.jobCode }}</strong></div>
        <div><span>状态</span><el-tag :type="resultType(detail.instance.status)" effect="light">{{ detail.instance.status }}</el-tag></div>
        <div><span>耗时</span><strong class="mono">{{ detail.instance.durationMs }}ms</strong></div>
      </div>
      <el-table :data="detail.steps || []" style="margin-top:14px">
        <el-table-column prop="stepCode" label="步骤" width="160" />
        <el-table-column prop="stepName" label="名称" min-width="180" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }"><el-tag :type="resultType(row.status)" effect="light">{{ row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="readCount" label="读取" width="80" align="right" />
        <el-table-column prop="writeCount" label="成功" width="80" align="right" />
        <el-table-column prop="skipCount" label="失败" width="80" align="right" />
        <el-table-column prop="message" label="信息" min-width="220" show-overflow-tooltip />
      </el-table>
      <template #footer><el-button @click="detailVisible = false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { batchApi } from '@/api'
import { dt } from '@/utils/format'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const loading = ref(false)
const runningCode = ref('')
const jobs = ref<any[]>([])
const instances = ref<any[]>([])
const detailVisible = ref(false)
const detail = ref<any>({})
const canRun = computed(() => store.hasPerm('vat:batch:run'))
const failCount = computed(() => instances.value.filter((i) => i.status === 'FAILED').length)

function jobStatusType(status: string) {
  return status === 'RUNNING' ? 'primary' : 'info'
}

function resultType(status: string) {
  return status === 'SUCCESS' ? 'success' : status === 'PARTIAL' ? 'warning' : status === 'FAILED' ? 'danger' : 'primary'
}

async function load() {
  loading.value = true
  try {
    const [jobRes, instanceRes]: any[] = await Promise.all([
      batchApi.jobs(),
      batchApi.instances({ page: 1, size: 20 })
    ])
    jobs.value = jobRes.data || []
    instances.value = instanceRes.data.records || []
  } finally {
    loading.value = false
  }
}

async function run(row: any) {
  const params: any = {}
  if (row.jobCode === 'RETURN_GENERATE' || row.jobCode === 'RECON') {
    params.taxPeriod = new Date().toISOString().slice(0, 7)
  }
  await ElMessageBox.confirm(`确认运行作业「${row.jobName}」吗？`, '运行批处理', { type: 'warning' })
  runningCode.value = row.jobCode
  try {
    const res: any = await batchApi.run(row.jobCode, params)
    if (res.data.status === 'SUCCESS') {
      ElMessage.success(`执行成功：${res.data.message}`)
    } else {
      ElMessage.warning(`执行${res.data.status}：${res.data.message}`)
    }
    load()
  } finally {
    runningCode.value = ''
  }
}

async function toggle(row: any, enabled: boolean) {
  await batchApi.toggle(row.id, enabled ? 1 : 0)
  ElMessage.success(enabled ? '作业已启用' : '作业已停用')
  load()
}

async function openDetail(row: any) {
  const res: any = await batchApi.instance(row.id)
  detail.value = res.data
  detailVisible.value = true
}

onMounted(load)
</script>

<style scoped>
.spacer {
  flex: 1;
}

.job-name {
  font-size: 13px;
  font-weight: 650;
  color: var(--ink-2);
}

.instance-head {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 18px;
  padding: 14px 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #eff6ff, #f0fdfa);
  border: 1px solid #dbeafe;
}

.instance-head div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12.5px;
}

.instance-head span {
  color: var(--muted);
}
</style>