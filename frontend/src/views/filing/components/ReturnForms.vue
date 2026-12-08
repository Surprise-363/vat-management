<template>
  <div class="return-forms" v-loading="loading">
    <div class="forms-head">
      <div>
        <div class="forms-title">申报表主表与附表</div>
        <div class="muted" style="font-size:11.5px">模板版本 2026.1 · 共 {{ forms.length }} 张表单</div>
      </div>
      <el-tag :type="checks.every(c => c.status === 'OK') ? 'success' : 'warning'" effect="light">
        勾稽 {{ checks.filter(c => c.status === 'OK').length }}/{{ checks.length }} 通过
      </el-tag>
    </div>

    <el-tabs v-model="active" v-if="forms.length">
      <el-tab-pane v-for="form in forms" :key="form.formCode" :label="form.formName" :name="form.formCode">
        <div class="form-meta">
          <span class="mono">{{ form.formCode }}</span>
          <span>{{ form.formType === 'MAIN' ? '主表' : '附表' }}</span>
          <span>版本 {{ form.version }}</span>
        </div>
        <el-table :data="form.lines" size="small">
          <el-table-column prop="lineCode" label="栏次" width="90">
            <template #default="{ row }"><span class="mono">{{ row.lineCode }}</span></template>
          </el-table-column>
          <el-table-column prop="lineName" label="项目" min-width="260" />
          <el-table-column label="金额" width="160" align="right">
            <template #default="{ row }"><span class="money amount-strong">¥ {{ money(row.amount) }}</span></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <div class="checks-block">
      <div class="section-title">
        <h3>表间勾稽</h3>
        <span class="sub">容差 0.01 元</span>
      </div>
      <el-table :data="checks" size="small">
        <el-table-column prop="name" label="勾稽项" min-width="260" />
        <el-table-column label="期望值" width="150" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.expected) }}</span></template>
        </el-table-column>
        <el-table-column label="实际值" width="150" align="right">
          <template #default="{ row }"><span class="money">¥ {{ money(row.actual) }}</span></template>
        </el-table-column>
        <el-table-column label="差异" width="130" align="right">
          <template #default="{ row }">
            <span :class="Math.abs(Number(row.diff)) <= 0.01 ? 'diff-ok' : 'diff-bad'">
              {{ Number(row.diff) >= 0 ? '+' : '' }}{{ money(row.diff) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="结论" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'OK' ? 'success' : 'danger'" effect="light">{{ row.status === 'OK' ? '一致' : '差异' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { filingApi } from '@/api'
import { money } from '@/utils/format'

const props = defineProps<{ returnId: number }>()
const loading = ref(false)
const active = ref('')
const forms = ref<any[]>([])
const checks = ref<any[]>([])

async function load() {
  if (!props.returnId) return
  loading.value = true
  try {
    const [formRes, checkRes]: any[] = await Promise.all([
      filingApi.forms(props.returnId),
      filingApi.validate(props.returnId)
    ])
    forms.value = formRes.data || []
    checks.value = checkRes.data || []
    if (forms.value.length && !forms.value.some((f) => f.formCode === active.value)) {
      active.value = forms.value[0].formCode
    }
  } finally {
    loading.value = false
  }
}

watch(() => props.returnId, load)
onMounted(load)
</script>

<style scoped>
.return-forms {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px dashed var(--line);
}

.forms-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.forms-title {
  font-size: 14px;
  font-weight: 700;
  color: var(--ink);
}

.form-meta {
  display: flex;
  gap: 14px;
  margin-bottom: 8px;
  font-size: 11px;
  color: var(--muted-2);
}

.checks-block {
  margin-top: 18px;
  padding-top: 12px;
  border-top: 1px dashed var(--line);
}
</style>