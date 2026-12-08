<template>
  <div class="page">
    <div class="table-card">
      <el-tabs v-model="tab">
        <el-tab-pane label="税率配置" name="rates">
          <div class="filter-bar">
            <span class="muted" style="font-size:12px">保险服务一般计税 6%，农险与出口货物保险按免税标识处理</span>
            <span class="spacer"></span>
            <el-button v-perm="'vat:config:edit'" type="primary" @click="openRate()">
              <el-icon><Plus /></el-icon> 新增税率
            </el-button>
          </div>
          <el-table :data="rates" v-loading="loading">
            <el-table-column prop="name" label="税率名称" min-width="160" />
            <el-table-column label="税率" width="100" align="center">
              <template #default="{ row }"><span class="rate-badge">{{ (Number(row.rate) * 100).toFixed(2) }}%</span></template>
            </el-table-column>
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column prop="effectiveFrom" label="生效日期" width="120" />
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="说明" min-width="180" show-overflow-tooltip />
            <el-table-column label="操作" width="90" fixed="right">
              <template #default="{ row }">
                <el-button v-perm="'vat:config:edit'" link type="primary" @click="openRate(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="税收分类编码" name="codes">
          <div class="filter-bar">
            <span class="muted" style="font-size:12px">开票时按业务类型匹配税收分类编码与税率</span>
            <span class="spacer"></span>
            <el-button v-perm="'vat:config:edit'" type="primary" @click="openCode()">
              <el-icon><Plus /></el-icon> 新增编码
            </el-button>
          </div>
          <el-table :data="codes" v-loading="loading">
            <el-table-column prop="code" label="编码" width="150">
              <template #default="{ row }"><span class="mono">{{ row.code }}</span></template>
            </el-table-column>
            <el-table-column prop="name" label="名称" min-width="170" />
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column label="税率" width="100" align="center">
              <template #default="{ row }"><span class="rate-badge">{{ (Number(row.rate) * 100).toFixed(0) }}%</span></template>
            </el-table-column>
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="说明" min-width="180" show-overflow-tooltip />
            <el-table-column label="操作" width="90" fixed="right">
              <template #default="{ row }">
                <el-button v-perm="'vat:config:edit'" link type="primary" @click="openCode(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="纳税主体" name="orgs">
          <div class="filter-bar">
            <span class="muted" style="font-size:12px">总公司汇总纳税，分支机构可配置就地预缴参数</span>
            <span class="spacer"></span>
            <el-button v-perm="'vat:config:edit'" type="primary" @click="openOrg()">
              <el-icon><Plus /></el-icon> 新增主体
            </el-button>
          </div>
          <el-table :data="orgs" v-loading="loading">
            <el-table-column prop="code" label="机构编码" width="120">
              <template #default="{ row }"><span class="mono">{{ row.code }}</span></template>
            </el-table-column>
            <el-table-column prop="name" label="机构名称" min-width="180" />
            <el-table-column prop="taxNo" label="纳税人识别号" min-width="190">
              <template #default="{ row }"><span class="mono" style="font-size:11.5px">{{ row.taxNo }}</span></template>
            </el-table-column>
            <el-table-column label="类型" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="row.orgType === 'HQ' ? 'danger' : 'primary'" effect="light">
                  {{ row.orgType === 'HQ' ? '总公司' : '分支机构' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="说明" min-width="160" show-overflow-tooltip />
            <el-table-column label="操作" width="90" fixed="right">
              <template #default="{ row }">
                <el-button v-perm="'vat:config:edit'" link type="primary" @click="openOrg(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="规则与日历" name="advanced">
          <AdvancedConfig />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="rateVisible" :title="rateForm.id ? '编辑税率' : '新增税率'" width="520px" destroy-on-close>
      <el-form label-width="96px">
        <el-form-item label="名称" required><el-input v-model="rateForm.name" /></el-form-item>
        <el-form-item label="税率" required>
          <el-input-number v-model="rateForm.rate" :min="0" :max="1" :step="0.01" :precision="4" style="width:100%" />
        </el-form-item>
        <el-form-item label="分类"><el-input v-model="rateForm.category" /></el-form-item>
        <el-form-item label="生效日期">
          <el-date-picker v-model="rateForm.effectiveFrom" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="rateForm.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">停用</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="说明"><el-input v-model="rateForm.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rateVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveRate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="codeVisible" :title="codeForm.id ? '编辑编码' : '新增编码'" width="540px" destroy-on-close>
      <el-form label-width="96px">
        <el-form-item label="编码" required><el-input v-model="codeForm.code" /></el-form-item>
        <el-form-item label="名称" required><el-input v-model="codeForm.name" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="codeForm.category" /></el-form-item>
        <el-form-item label="税率">
          <el-input-number v-model="codeForm.rate" :min="0" :max="1" :step="0.01" :precision="4" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="codeForm.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">停用</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="说明"><el-input v-model="codeForm.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="codeVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveCode">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="orgVisible" :title="orgForm.id ? '编辑主体' : '新增主体'" width="560px" destroy-on-close>
      <el-form label-width="110px">
        <el-form-item label="机构编码" required><el-input v-model="orgForm.code" /></el-form-item>
        <el-form-item label="机构名称" required><el-input v-model="orgForm.name" /></el-form-item>
        <el-form-item label="纳税人识别号"><el-input v-model="orgForm.taxNo" /></el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="orgForm.orgType">
            <el-radio value="HQ">总公司</el-radio>
            <el-radio value="BRANCH">分支机构</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="orgForm.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">停用</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="说明"><el-input v-model="orgForm.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="orgVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveOrg">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { configApi } from '@/api'
import AdvancedConfig from './components/AdvancedConfig.vue'

const tab = ref('rates')
const loading = ref(false)
const saving = ref(false)
const rates = ref<any[]>([])
const codes = ref<any[]>([])
const orgs = ref<any[]>([])
const rateVisible = ref(false)
const codeVisible = ref(false)
const orgVisible = ref(false)
const rateForm = reactive<any>({})
const codeForm = reactive<any>({})
const orgForm = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const [r, c, o]: any[] = await Promise.all([configApi.rates(), configApi.codes(), configApi.orgs()])
    rates.value = r.data || []
    codes.value = c.data || []
    orgs.value = o.data || []
  } finally {
    loading.value = false
  }
}

function openRate(row?: any) {
  Object.assign(rateForm, row ? { ...row } : {
    id: null, name: '', rate: 0.06, category: '保险服务', effectiveFrom: new Date().toISOString().slice(0, 10),
    status: 1, remark: ''
  })
  rateVisible.value = true
}

function openCode(row?: any) {
  Object.assign(codeForm, row ? { ...row } : {
    id: null, code: '', name: '', category: '保险服务', rate: 0.06, status: 1, remark: ''
  })
  codeVisible.value = true
}

function openOrg(row?: any) {
  Object.assign(orgForm, row ? { ...row } : {
    id: null, code: '', name: '', taxNo: '', orgType: 'BRANCH', status: 1, remark: ''
  })
  orgVisible.value = true
}

async function saveRate() {
  if (!rateForm.name) { ElMessage.warning('请填写名称'); return }
  saving.value = true
  try {
    await configApi.saveRate(rateForm.id, { ...rateForm })
    ElMessage.success('税率已保存')
    rateVisible.value = false
    load()
  } finally { saving.value = false }
}

async function saveCode() {
  if (!codeForm.code || !codeForm.name) { ElMessage.warning('请填写编码与名称'); return }
  saving.value = true
  try {
    await configApi.saveCode(codeForm.id, { ...codeForm })
    ElMessage.success('编码已保存')
    codeVisible.value = false
    load()
  } finally { saving.value = false }
}

async function saveOrg() {
  if (!orgForm.code || !orgForm.name) { ElMessage.warning('请填写机构编码与名称'); return }
  saving.value = true
  try {
    await configApi.saveOrg(orgForm.id, { ...orgForm })
    ElMessage.success('纳税主体已保存')
    orgVisible.value = false
    load()
  } finally { saving.value = false }
}

onMounted(load)
</script>

<style scoped>
.spacer {
  flex: 1;
}

.rate-badge {
  display: inline-flex;
  padding: 2px 8px;
  border-radius: 999px;
  background: #eff6ff;
  color: #1d4ed8;
  font-family: 'JetBrains Mono', Consolas, monospace;
  font-size: 11.5px;
  font-weight: 650;
}
</style>