<template>
  <div class="page" v-loading="loading">
    <div class="gateway-hero">
      <div class="gateway-left">
        <div class="gateway-badge"><span class="dot"></span> {{ status.mode === 'mock' ? 'MOCK ADAPTER' : 'PRODUCTION' }}</div>
        <div class="gateway-title">税局通道 · {{ status.gatewayMode || status.mode }}</div>
        <div class="gateway-desc">{{ status.description }}</div>
        <div class="gateway-meta">
          <span>开票主体：{{ status.sellerName }}</span>
          <span>适配器：TaxBureauGateway</span>
        </div>
      </div>
      <div class="gateway-stats">
        <div>
          <span>成功调用</span>
          <strong>{{ status.successCount || 0 }}</strong>
        </div>
        <div>
          <span>失败调用</span>
          <strong class="bad">{{ status.failedCount || 0 }}</strong>
        </div>
      </div>
    </div>

    <div class="adapter-grid">
      <div class="adapter-card">
        <div class="adapter-icon"><el-icon><Postcard /></el-icon></div>
        <div>
          <div class="adapter-name">开票与红冲</div>
          <div class="adapter-desc">蓝票、红字确认、免税发票、税局回执</div>
        </div>
      </div>
      <div class="adapter-card">
        <div class="adapter-icon"><el-icon><Search /></el-icon></div>
        <div>
          <div class="adapter-name">发票查验</div>
          <div class="adapter-desc">进项发票验真、异常票识别</div>
        </div>
      </div>
      <div class="adapter-card">
        <div class="adapter-icon"><el-icon><Memo /></el-icon></div>
        <div>
          <div class="adapter-name">申报与缴款</div>
          <div class="adapter-desc">申报表提交、受理回执、完税凭证</div>
        </div>
      </div>
      <div class="adapter-card">
        <div class="adapter-icon"><el-icon><Switch /></el-icon></div>
        <div>
          <div class="adapter-name">可替换适配器</div>
          <div class="adapter-desc">生产可切换乐企 / 电子税务局 / 服务商</div>
        </div>
      </div>
    </div>

    <div class="table-card">
      <div class="filter-bar">
        <el-select v-model="query.channel" placeholder="通道" clearable style="width:150px" @change="search">
          <el-option label="税局" value="TAX_BUREAU" />
          <el-option label="费控" value="FEE_CONTROL" />
          <el-option label="收付费" value="PAYMENT" />
        </el-select>
        <el-select v-model="query.status" placeholder="结果" clearable style="width:130px" @change="search">
          <el-option label="成功" value="SUCCESS" />
          <el-option label="部分成功" value="PARTIAL" />
          <el-option label="失败" value="FAILED" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <span class="spacer"></span>
        <span class="muted" style="font-size:12px">接口报文已脱敏留痕，便于联调与审计</span>
      </div>

      <el-table :data="rows">
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="payload-grid">
              <div>
                <div class="payload-title">请求报文</div>
                <pre>{{ pretty(row.requestBody) }}</pre>
              </div>
              <div>
                <div class="payload-title">响应报文</div>
                <pre>{{ pretty(row.responseBody) }}</pre>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="通道" width="100">
          <template #default="{ row }">
            <span class="channel-pill" :class="'ch-' + row.channel">{{ channelText(row.channel) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="动作" width="130">
          <template #default="{ row }">{{ actionText(row.action) }}</template>
        </el-table-column>
        <el-table-column label="方向" width="70" align="center">
          <template #default="{ row }">{{ row.direction === 'IN' ? '入站' : '出站' }}</template>
        </el-table-column>
        <el-table-column prop="externalId" label="外部单号" min-width="170">
          <template #default="{ row }"><span class="mono" style="font-size:11.5px">{{ row.externalId || '—' }}</span></template>
        </el-table-column>
        <el-table-column prop="idempotencyKey" label="幂等键" min-width="170">
          <template #default="{ row }"><span class="mono muted" style="font-size:11px">{{ row.idempotencyKey || '—' }}</span></template>
        </el-table-column>
        <el-table-column label="结果" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' ? 'success' : row.status === 'PARTIAL' ? 'warning' : 'danger'" effect="light">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="150">
          <template #default="{ row }"><span class="muted">{{ dt(row.createTime) }}</span></template>
        </el-table-column>
        <template #empty><el-empty description="暂无接口调用" :image-size="90" /></template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { taxBureauApi } from '@/api'
import { dt } from '@/utils/format'

const loading = ref(false)
const status = ref<any>({})
const rows = ref<any[]>([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, channel: '', status: '' })

function channelText(channel: string) {
  return channel === 'TAX_BUREAU' ? '税局' : channel === 'FEE_CONTROL' ? '费控' : channel === 'PAYMENT' ? '收付费' : channel
}

function actionText(action: string) {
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

function pretty(value: string) {
  if (!value) return '—'
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
}

async function load() {
  loading.value = true
  try {
    const [statusRes, logRes]: any[] = await Promise.all([
      taxBureauApi.status(),
      taxBureauApi.logs({ ...query })
    ])
    status.value = statusRes.data || {}
    rows.value = logRes.data.records || []
    total.value = logRes.data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

onMounted(load)
</script>

<style scoped>
.gateway-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 24px 26px;
  margin-bottom: 16px;
  border-radius: 20px;
  color: #e8efff;
  background:
    radial-gradient(520px 300px at 92% -20%, rgba(37, 99, 235, 0.45), transparent 60%),
    linear-gradient(120deg, #0f1c34 0%, #12284a 62%, #0f3b3a 100%);
  box-shadow: 0 26px 60px -38px rgba(8, 15, 30, 0.9);
}

.gateway-badge {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 4px 11px;
  border-radius: 999px;
  border: 1px solid rgba(94, 234, 212, 0.24);
  background: rgba(94, 234, 212, 0.08);
  font-size: 9px;
  font-weight: 650;
  letter-spacing: 1.6px;
  color: #5eead4;
}

.gateway-badge .dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #2dd4bf;
  box-shadow: 0 0 8px #2dd4bf;
}

.gateway-title {
  margin-top: 10px;
  font-size: 20px;
  font-weight: 760;
  letter-spacing: 0.4px;
}

.gateway-desc {
  max-width: 680px;
  margin-top: 7px;
  font-size: 12.5px;
  line-height: 1.7;
  color: #9fb0cf;
}

.gateway-meta {
  display: flex;
  gap: 18px;
  margin-top: 12px;
  font-size: 11px;
  color: #7d8fb3;
}

.gateway-stats {
  display: flex;
  gap: 12px;
}

.gateway-stats div {
  min-width: 108px;
  padding: 14px 16px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(147, 197, 253, 0.18);
}

.gateway-stats span {
  display: block;
  font-size: 10.5px;
  color: #93a4c4;
}

.gateway-stats strong {
  display: block;
  margin-top: 5px;
  font-size: 24px;
  font-weight: 750;
  color: #f1f5ff;
}

.gateway-stats strong.bad {
  color: #fca5a5;
}

.adapter-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.adapter-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid var(--line);
  box-shadow: var(--shadow-card);
}

.adapter-icon {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 11px;
  background: var(--brand-soft);
  color: var(--brand-2);
}

.adapter-name {
  font-size: 12.5px;
  font-weight: 700;
  color: var(--ink-2);
}

.adapter-desc {
  margin-top: 3px;
  font-size: 10.5px;
  line-height: 1.5;
  color: var(--muted-2);
}

.channel-pill {
  display: inline-flex;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 10.5px;
  font-weight: 650;
}

.ch-TAX_BUREAU { background: #eff6ff; color: #1d4ed8; }
.ch-FEE_CONTROL { background: #f0fdfa; color: #0f766e; }
.ch-PAYMENT { background: #ecfdf5; color: #047857; }

.payload-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  padding: 12px 18px 18px;
}

.payload-title {
  margin-bottom: 6px;
  font-size: 11px;
  font-weight: 650;
  letter-spacing: 0.6px;
  color: var(--muted);
}

.payload-grid pre {
  margin: 0;
  padding: 12px;
  max-height: 220px;
  overflow: auto;
  border-radius: 10px;
  background: #0f172a;
  color: #cbd5e1;
  font-size: 11px;
  line-height: 1.6;
}

.spacer {
  flex: 1;
}

@media (max-width: 1200px) {
  .adapter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .payload-grid {
    grid-template-columns: 1fr;
  }
}
</style>