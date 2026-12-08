<template>
  <div v-loading="loading">
    <el-tabs v-model="tab">
      <el-tab-pane label="税政规则" name="rules">
        <div class="filter-bar">
          <span class="muted" style="font-size:12px">免税、纳税义务时点、进项转出、附加税费率等规则，按优先级与生效日期匹配。</span>
          <span class="spacer"></span>
          <el-button v-perm="'vat:config:edit'" type="primary" @click="openRule()">新增规则</el-button>
        </div>
        <el-table :data="rules">
          <el-table-column label="规则" min-width="220">
            <template #default="{ row }">
              <div class="strong">{{ row.ruleName }}</div>
              <div class="mono muted" style="font-size:10.5px">{{ row.ruleCode }} · v{{ row.version || '1' }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="ruleType" label="类型" width="150" />
          <el-table-column prop="priority" label="优先级" width="80" align="center" />
          <el-table-column label="条件" min-width="190" show-overflow-tooltip>
            <template #default="{ row }"><span class="mono muted" style="font-size:11px">{{ row.conditionJson || '—' }}</span></template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }"><el-button v-perm="'vat:config:edit'" link type="primary" @click="openRule(row)">编辑</el-button></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="映射配置" name="mappings">
        <div class="filter-bar">
          <el-select v-model="mappingType" placeholder="映射类型" clearable style="width:220px" @change="loadMappings">
            <el-option label="产品 → 税码" value="PRODUCT_TAX_CODE" />
            <el-option label="费用类别 → 进项" value="EXPENSE_CATEGORY" />
            <el-option label="转出原因 → 申报表栏次" value="REASON_RETURN_LINE" />
          </el-select>
          <span class="spacer"></span>
          <el-button v-perm="'vat:config:edit'" type="primary" @click="openMapping()">新增映射</el-button>
        </div>
        <el-table :data="mappings">
          <el-table-column prop="mappingType" label="类型" width="190" />
          <el-table-column label="源" min-width="180">
            <template #default="{ row }"><div>{{ row.sourceName || row.sourceCode }}</div><div class="mono muted" style="font-size:10.5px">{{ row.sourceCode }}</div></template>
          </el-table-column>
          <el-table-column label="目标" min-width="180">
            <template #default="{ row }"><div>{{ row.targetName || row.targetCode }}</div><div class="mono muted" style="font-size:10.5px">{{ row.targetCode }}</div></template>
          </el-table-column>
          <el-table-column label="税率" width="80" align="center">
            <template #default="{ row }"><span v-if="row.rate !== null && row.rate !== undefined">{{ (Number(row.rate) * 100).toFixed(2) }}%</span><span v-else class="muted">—</span></template>
          </el-table-column>
          <el-table-column prop="priority" label="优先级" width="80" align="center" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }"><el-button v-perm="'vat:config:edit'" link type="primary" @click="openMapping(row)">编辑</el-button></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="税期日历" name="calendar">
        <div class="filter-bar">
          <span class="muted" style="font-size:12px">控制税期开放、申报截止与缴款截止；关账税期不允许重新生成申报表。</span>
          <span class="spacer"></span>
          <el-button v-perm="'vat:config:edit'" type="primary" @click="openCalendar()">新增税期</el-button>
        </div>
        <el-table :data="calendars">
          <el-table-column prop="taxPeriod" label="税期" width="100" align="center" />
          <el-table-column prop="periodStart" label="开始日期" width="120" />
          <el-table-column prop="periodEnd" label="结束日期" width="120" />
          <el-table-column prop="filingDeadline" label="申报截止" width="120" />
          <el-table-column prop="paymentDeadline" label="缴款截止" width="120" />
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }"><el-tag :type="row.status === 'OPEN' ? 'success' : 'info'" effect="light">{{ row.status === 'OPEN' ? '开放' : '关账' }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="remark" label="说明" min-width="180" show-overflow-tooltip />
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }"><el-button v-perm="'vat:config:edit'" link type="primary" @click="openCalendar(row)">编辑</el-button></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="通道配置" name="channels">
        <div class="filter-bar">
          <span class="muted" style="font-size:12px">税局/发票平台通道与证书别名；生产密钥不落库，由密钥管理系统托管。</span>
          <span class="spacer"></span>
          <el-button v-perm="'vat:config:edit'" type="primary" @click="openChannel()">新增通道</el-button>
        </div>
        <el-table :data="channels">
          <el-table-column label="通道" min-width="200">
            <template #default="{ row }"><div class="strong">{{ row.channelName }}</div><div class="mono muted" style="font-size:10.5px">{{ row.channelCode }}</div></template>
          </el-table-column>
          <el-table-column prop="channelType" label="类型" width="150" />
          <el-table-column prop="mode" label="模式" width="90" />
          <el-table-column prop="endpoint" label="地址" min-width="220" show-overflow-tooltip />
          <el-table-column prop="certAlias" label="证书别名" width="110" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }"><el-button v-perm="'vat:config:edit'" link type="primary" @click="openChannel(row)">编辑</el-button></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="总分机构" name="consolidation">
        <div class="filter-bar">
          <span class="muted" style="font-size:12px">总公司汇总、分支机构就地预缴与分摊比例。</span>
          <span class="spacer"></span>
          <el-button v-perm="'vat:config:edit'" type="primary" @click="openConsolidation()">新增机构</el-button>
        </div>
        <el-table :data="consolidations">
          <el-table-column label="纳税主体" min-width="180">
            <template #default="{ row }">{{ orgName(row.orgId) }}<span class="mono muted" style="font-size:10.5px"> #{{ row.orgId }}</span></template>
          </el-table-column>
          <el-table-column label="上级机构" width="140">
            <template #default="{ row }">{{ row.parentId ? orgName(row.parentId) : '—' }}</template>
          </el-table-column>
          <el-table-column prop="consolidationType" label="类型" width="100" align="center" />
          <el-table-column label="预缴率" width="100" align="center">
            <template #default="{ row }">{{ (Number(row.prepayRate || 0) * 100).toFixed(2) }}%</template>
          </el-table-column>
          <el-table-column label="分摊比例" width="110" align="center">
            <template #default="{ row }">{{ (Number(row.shareRatio || 0) * 100).toFixed(2) }}%</template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }"><el-button v-perm="'vat:config:edit'" link type="primary" @click="openConsolidation(row)">编辑</el-button></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="ruleVisible" :title="ruleForm.id ? '编辑规则' : '新增规则'" width="680px" destroy-on-close>
      <el-form label-width="96px">
        <div class="form-grid">
          <el-form-item label="规则编码" required><el-input v-model="ruleForm.ruleCode" /></el-form-item>
          <el-form-item label="规则名称" required><el-input v-model="ruleForm.ruleName" /></el-form-item>
          <el-form-item label="规则类型">
            <el-select v-model="ruleForm.ruleType" style="width:100%">
              <el-option v-for="t in ruleTypes" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
          <el-form-item label="优先级"><el-input-number v-model="ruleForm.priority" :min="1" style="width:100%" /></el-form-item>
          <el-form-item label="生效日期"><el-date-picker v-model="ruleForm.effectiveFrom" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
          <el-form-item label="版本"><el-input v-model="ruleForm.version" /></el-form-item>
        </div>
        <el-form-item label="条件 JSON"><el-input v-model="ruleForm.conditionJson" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="动作 JSON"><el-input v-model="ruleForm.actionJson" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="ruleForm.description" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="ruleForm.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">停用</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="ruleVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="saveRule">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="mappingVisible" :title="mappingForm.id ? '编辑映射' : '新增映射'" width="680px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="映射类型">
          <el-select v-model="mappingForm.mappingType" style="width:100%">
            <el-option label="产品 → 税码" value="PRODUCT_TAX_CODE" />
            <el-option label="费用类别 → 进项" value="EXPENSE_CATEGORY" />
            <el-option label="转出原因 → 申报栏次" value="REASON_RETURN_LINE" />
          </el-select>
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="源编码" required><el-input v-model="mappingForm.sourceCode" /></el-form-item>
          <el-form-item label="源名称"><el-input v-model="mappingForm.sourceName" /></el-form-item>
          <el-form-item label="目标编码"><el-input v-model="mappingForm.targetCode" /></el-form-item>
          <el-form-item label="目标名称"><el-input v-model="mappingForm.targetName" /></el-form-item>
          <el-form-item label="税率"><el-input-number v-model="mappingForm.rate" :min="0" :max="1" :step="0.01" :precision="4" style="width:100%" /></el-form-item>
          <el-form-item label="优先级"><el-input-number v-model="mappingForm.priority" :min="1" style="width:100%" /></el-form-item>
        </div>
        <el-form-item label="说明"><el-input v-model="mappingForm.remark" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="mappingForm.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">停用</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="mappingVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="saveMapping">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="calendarVisible" :title="calendarForm.id ? '编辑税期' : '新增税期'" width="600px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="税期" required><el-date-picker v-model="calendarForm.taxPeriod" type="month" value-format="YYYY-MM" style="width:100%" /></el-form-item>
        <div class="form-grid">
          <el-form-item label="开始日期"><el-date-picker v-model="calendarForm.periodStart" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
          <el-form-item label="结束日期"><el-date-picker v-model="calendarForm.periodEnd" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
          <el-form-item label="申报截止"><el-date-picker v-model="calendarForm.filingDeadline" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
          <el-form-item label="缴款截止"><el-date-picker v-model="calendarForm.paymentDeadline" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        </div>
        <el-form-item label="状态">
          <el-radio-group v-model="calendarForm.status"><el-radio value="OPEN">开放</el-radio><el-radio value="CLOSED">关账</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="说明"><el-input v-model="calendarForm.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="calendarVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="saveCalendar">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="channelVisible" :title="channelForm.id ? '编辑通道' : '新增通道'" width="660px" destroy-on-close>
      <el-form label-width="100px">
        <div class="form-grid">
          <el-form-item label="通道编码" required><el-input v-model="channelForm.channelCode" /></el-form-item>
          <el-form-item label="通道名称" required><el-input v-model="channelForm.channelName" /></el-form-item>
          <el-form-item label="通道类型">
            <el-select v-model="channelForm.channelType" style="width:100%">
              <el-option label="税局" value="TAX_BUREAU" />
              <el-option label="发票平台" value="INVOICE_PLATFORM" />
            </el-select>
          </el-form-item>
          <el-form-item label="模式"><el-input v-model="channelForm.mode" placeholder="mock/leqi/etax/vendor" /></el-form-item>
          <el-form-item label="证书别名"><el-input v-model="channelForm.certAlias" /></el-form-item>
          <el-form-item label="超时(ms)"><el-input-number v-model="channelForm.timeoutMs" :min="1000" style="width:100%" /></el-form-item>
        </div>
        <el-form-item label="地址"><el-input v-model="channelForm.endpoint" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="channelForm.remark" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="channelForm.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">停用</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="channelVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="saveChannel">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="consolidationVisible" :title="consolidationForm.id ? '编辑机构汇总' : '新增机构汇总'" width="600px" destroy-on-close>
      <el-form label-width="110px">
        <el-form-item label="纳税主体">
          <el-select v-model="consolidationForm.orgId" style="width:100%">
            <el-option v-for="o in orgs" :key="o.id" :label="o.name" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上级机构">
          <el-select v-model="consolidationForm.parentId" clearable style="width:100%">
            <el-option v-for="o in orgs" :key="o.id" :label="o.name" :value="o.id" />
          </el-select>
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="类型">
            <el-select v-model="consolidationForm.consolidationType" style="width:100%">
              <el-option label="总公司" value="HQ" />
              <el-option label="分支机构" value="BRANCH" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="consolidationForm.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">停用</el-radio></el-radio-group>
          </el-form-item>
          <el-form-item label="预缴率"><el-input-number v-model="consolidationForm.prepayRate" :min="0" :max="1" :step="0.01" :precision="4" style="width:100%" /></el-form-item>
          <el-form-item label="分摊比例"><el-input-number v-model="consolidationForm.shareRatio" :min="0" :max="1" :step="0.01" :precision="4" style="width:100%" /></el-form-item>
        </div>
        <el-form-item label="说明"><el-input v-model="consolidationForm.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="consolidationVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="saveConsolidation">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { configApi } from '@/api'

const loading = ref(false)
const saving = ref(false)
const tab = ref('rules')
const rules = ref<any[]>([])
const mappings = ref<any[]>([])
const calendars = ref<any[]>([])
const channels = ref<any[]>([])
const consolidations = ref<any[]>([])
const orgs = ref<any[]>([])
const mappingType = ref('')

const ruleTypes = ['EXEMPTION', 'TAX_OBLIGATION', 'INPUT_TRANSFER', 'SURTAX', 'ALERT']
const ruleVisible = ref(false)
const mappingVisible = ref(false)
const calendarVisible = ref(false)
const channelVisible = ref(false)
const consolidationVisible = ref(false)
const ruleForm = reactive<any>({})
const mappingForm = reactive<any>({})
const calendarForm = reactive<any>({})
const channelForm = reactive<any>({})
const consolidationForm = reactive<any>({})

function orgName(id: number) {
  return orgs.value.find((o) => o.id === id)?.name || `#${id}`
}

async function loadAll() {
  loading.value = true
  try {
    const [r, m, c, ch, co, org]: any[] = await Promise.all([
      configApi.rules(), configApi.mappings(mappingType.value || undefined),
      configApi.calendar(), configApi.channels(), configApi.consolidation(), configApi.orgs()
    ])
    rules.value = r.data || []
    mappings.value = m.data || []
    calendars.value = c.data || []
    channels.value = ch.data || []
    consolidations.value = co.data || []
    orgs.value = org.data || []
  } finally {
    loading.value = false
  }
}

async function loadMappings() {
  const res: any = await configApi.mappings(mappingType.value || undefined)
  mappings.value = res.data || []
}

function openRule(row?: any) {
  Object.assign(ruleForm, row ? { ...row } : {
    id: null, ruleCode: '', ruleName: '', ruleType: 'EXEMPTION', conditionJson: '{}', actionJson: '{}',
    priority: 100, effectiveFrom: new Date().toISOString().slice(0, 10), version: '2026.1', status: 1, description: ''
  })
  ruleVisible.value = true
}

function openMapping(row?: any) {
  Object.assign(mappingForm, row ? { ...row } : {
    id: null, mappingType: 'PRODUCT_TAX_CODE', sourceCode: '', sourceName: '', targetCode: '',
    targetName: '', rate: 0.06, priority: 100, effectiveFrom: new Date().toISOString().slice(0, 10), status: 1, remark: ''
  })
  mappingVisible.value = true
}

function openCalendar(row?: any) {
  Object.assign(calendarForm, row ? { ...row } : {
    id: null, taxPeriod: new Date().toISOString().slice(0, 7), periodStart: '', periodEnd: '',
    filingDeadline: '', paymentDeadline: '', status: 'OPEN', remark: ''
  })
  calendarVisible.value = true
}

function openChannel(row?: any) {
  Object.assign(channelForm, row ? { ...row } : {
    id: null, channelCode: '', channelName: '', channelType: 'TAX_BUREAU', mode: 'mock', endpoint: '',
    certAlias: 'demo', timeoutMs: 30000, status: 1, remark: ''
  })
  channelVisible.value = true
}

function openConsolidation(row?: any) {
  Object.assign(consolidationForm, row ? { ...row } : {
    id: null, orgId: orgs.value[0]?.id, parentId: 1, consolidationType: 'BRANCH',
    prepayRate: 0.01, shareRatio: 0, status: 1, remark: ''
  })
  consolidationVisible.value = true
}

async function saveRule() {
  if (!ruleForm.ruleCode || !ruleForm.ruleName) { ElMessage.warning('请填写规则编码与名称'); return }
  saving.value = true
  try { await configApi.saveRule(ruleForm.id, { ...ruleForm }); ElMessage.success('规则已保存'); ruleVisible.value = false; loadAll() } finally { saving.value = false }
}

async function saveMapping() {
  if (!mappingForm.mappingType || !mappingForm.sourceCode) { ElMessage.warning('请填写映射类型与源编码'); return }
  saving.value = true
  try { await configApi.saveMapping(mappingForm.id, { ...mappingForm }); ElMessage.success('映射已保存'); mappingVisible.value = false; loadMappings() } finally { saving.value = false }
}

async function saveCalendar() {
  if (!calendarForm.taxPeriod) { ElMessage.warning('请选择税期'); return }
  saving.value = true
  try { await configApi.saveCalendar(calendarForm.id, { ...calendarForm }); ElMessage.success('税期已保存'); calendarVisible.value = false; loadAll() } finally { saving.value = false }
}

async function saveChannel() {
  if (!channelForm.channelCode || !channelForm.channelName) { ElMessage.warning('请填写通道编码与名称'); return }
  saving.value = true
  try { await configApi.saveChannel(channelForm.id, { ...channelForm }); ElMessage.success('通道已保存'); channelVisible.value = false; loadAll() } finally { saving.value = false }
}

async function saveConsolidation() {
  if (!consolidationForm.orgId) { ElMessage.warning('请选择纳税主体'); return }
  saving.value = true
  try { await configApi.saveConsolidation(consolidationForm.id, { ...consolidationForm }); ElMessage.success('机构汇总已保存'); consolidationVisible.value = false; loadAll() } finally { saving.value = false }
}

onMounted(loadAll)
</script>

<style scoped>
.spacer {
  flex: 1;
}

.strong {
  font-size: 12.5px;
  font-weight: 650;
  color: var(--ink-2);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}
</style>