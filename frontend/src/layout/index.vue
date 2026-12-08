<template>
  <div class="shell">
    <aside class="sidebar" :class="{ collapsed }">
      <div class="brand">
        <div class="vat-mark sidebar-mark">V</div>
        <div v-if="!collapsed" class="brand-text">
          <div class="brand-name">VAT<span>Manager</span></div>
          <div class="brand-sub">TAX OPERATIONS</div>
        </div>
      </div>

      <el-scrollbar class="menu-scroll">
        <el-menu :default-active="activePath" :collapse="collapsed" :collapse-transition="false"
                 :default-openeds="['销项管理', '进项管理', '申报与对账']" class="side-menu" router>
          <template v-for="item in visibleMenu" :key="item.title">
            <el-sub-menu v-if="item.children" :index="item.title">
              <template #title>
                <el-icon><component :is="item.icon" /></el-icon>
                <span>{{ item.title }}</span>
              </template>
              <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
                <el-icon><component :is="child.icon" /></el-icon>
                <span>{{ child.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="item.path">
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>

      <div class="side-foot" v-if="!collapsed">
        <div class="side-foot-card">
          <div class="side-foot-title">税局通道</div>
          <div class="side-foot-desc">Mock Adapter · 可切换乐企/电子税务局</div>
          <div class="side-foot-bar"><i></i></div>
        </div>
        <div class="side-status"><span class="pulse"></span> 服务运行正常 · v1.0</div>
      </div>
    </aside>

    <div class="workspace">
      <header class="topbar">
        <div class="topbar-left">
          <button class="icon-btn" @click="collapsed = !collapsed">
            <el-icon :size="17"><Expand v-if="collapsed" /><Fold v-else /></el-icon>
          </button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">VAT Manager</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="topbar-right">
          <div class="clock">
            <span class="clock-time">{{ clockTime }}</span>
            <span class="clock-date">{{ clockDate }}</span>
          </div>
          <span class="role-pill">{{ store.role?.name || '成员' }}</span>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-chip">
              <span class="avatar user-avatar round">{{ avatarText }}</span>
              <span class="user-name">{{ store.userInfo.nickname || store.userInfo.username }}</span>
              <el-icon :size="12" color="#94a3b8"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password">
                  <el-icon><Key /></el-icon> 修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <div class="page-heading">
          <div>
            <div class="page-kicker">{{ route.meta.kicker || 'WORKSPACE' }}</div>
            <h1 class="page-title">{{ route.meta.title }}</h1>
            <p class="page-desc" v-if="route.meta.desc">{{ route.meta.desc }}</p>
          </div>
          <div class="heading-side">
            <span class="live-pill"><span class="pulse"></span> LIVE</span>
          </div>
        </div>

        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>

  <el-dialog v-model="pwdVisible" title="修改密码" width="420px" destroy-on-close>
    <el-form label-width="86px">
      <el-form-item label="原密码">
        <el-input v-model="pwdForm.oldPassword" type="password" show-password />
      </el-form-item>
      <el-form-item label="新密码">
        <el-input v-model="pwdForm.newPassword" type="password" show-password />
      </el-form-item>
      <el-form-item label="确认密码">
        <el-input v-model="pwdForm.confirm" type="password" show-password />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="pwdVisible = false">取消</el-button>
      <el-button type="primary" @click="changePassword">确认修改</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api'

const store = useUserStore()
const route = useRoute()
const router = useRouter()
const collapsed = ref(false)
const pwdVisible = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const menu = [
  { title: '税务工作台', path: '/dashboard', icon: 'Odometer', perm: 'vat:dashboard:view' },
  {
    title: '销项管理',
    icon: 'Tickets',
    children: [
      { title: '保单与开票', path: '/output/policies', icon: 'Document', perm: 'vat:output:list' },
      { title: '销项发票', path: '/output/invoices', icon: 'Postcard', perm: 'vat:output:list' }
    ]
  },
  {
    title: '进项管理',
    icon: 'Files',
    children: [
      { title: '进项发票', path: '/input/invoices', icon: 'Collection', perm: 'vat:input:list' },
      { title: '进项转出', path: '/input/transfers', icon: 'RefreshLeft', perm: 'vat:transfer:list' }
    ]
  },
  {
    title: '申报与对账',
    icon: 'DataAnalysis',
    children: [
      { title: '申报台账', path: '/filing', icon: 'Memo', perm: 'vat:filing:list' },
      { title: '对账中心', path: '/recon', icon: 'ScaleToOriginal', perm: 'vat:recon:view' }
    ]
  },
  {
    title: '运行管理',
    icon: 'Cpu',
    children: [
      { title: '数据接入', path: '/source', icon: 'Download', perm: 'vat:source:list' },
      { title: '批处理中心', path: '/batch', icon: 'Operation', perm: 'vat:batch:list' }
    ]
  },
  { title: '税局通道', path: '/tax-bureau', icon: 'Connection', perm: 'vat:taxbureau:view' },
  { title: '基础配置', path: '/config', icon: 'Setting', perm: 'vat:config:list' },
  {
    title: '系统设置',
    icon: 'Lock',
    children: [
      { title: '用户管理', path: '/system/users', icon: 'UserFilled', perm: 'system:user:list' },
      { title: '角色权限', path: '/system/roles', icon: 'Key', perm: 'system:role:list' }
    ]
  }
]

const visibleMenu = computed(() =>
  menu
    .map((item: any) => {
      if (item.children) {
        return { ...item, children: item.children.filter((c: any) => store.hasPerm(c.perm)) }
      }
      return item
    })
    .filter((item: any) => (item.children ? item.children.length > 0 : store.hasPerm(item.perm)))
)

const activePath = computed(() => route.path)
const avatarText = computed(() => (store.userInfo.nickname || store.userInfo.username || 'U').slice(0, 1))

const clockDate = ref('')
const clockTime = ref('')
let timer: any = null

function tick() {
  const now = new Date()
  const pad = (n: number) => String(n).padStart(2, '0')
  clockTime.value = `${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  const weeks = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  clockDate.value = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${weeks[now.getDay()]}`
}

function handleCommand(command: string) {
  if (command === 'password') {
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirm = ''
    pwdVisible.value = true
  } else if (command === 'logout') {
    ElMessageBox.confirm('确认退出当前账号吗？', '退出登录', { type: 'warning' })
      .then(async () => {
        await store.logout()
        router.push('/login')
      })
      .catch(() => {})
  }
}

async function changePassword() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写完整密码')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  await authApi.changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
  ElMessage.success('密码修改成功，请重新登录')
  pwdVisible.value = false
  await store.logout()
  router.push('/login')
}

onMounted(() => {
  tick()
  timer = setInterval(tick, 1000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.shell {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 16px;
  height: 100vh;
  padding: 16px;
}

.sidebar {
  width: 242px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  border-radius: 22px;
  background:
    radial-gradient(420px 260px at 110% -6%, rgba(37, 99, 235, 0.42), transparent 62%),
    radial-gradient(340px 240px at -20% 108%, rgba(13, 148, 136, 0.24), transparent 60%),
    linear-gradient(180deg, #101b31 0%, #091120 100%);
  box-shadow: 0 30px 70px -34px rgba(8, 15, 30, 0.85), inset 0 1px 0 rgba(255, 255, 255, 0.06);
  transition: width 0.24s ease;
  overflow: hidden;
}

.sidebar.collapsed {
  width: 78px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 22px 18px 16px;
}

.sidebar-mark {
  flex-shrink: 0;
  font-size: 21px;
}

.brand-name {
  font-size: 17px;
  font-weight: 800;
  letter-spacing: 0.5px;
  color: #f1f5ff;
}

.brand-name span {
  background: linear-gradient(90deg, #93c5fd, #5eead4);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.brand-sub {
  margin-top: 3px;
  font-size: 8.5px;
  letter-spacing: 2.6px;
  color: #5c729c;
}

.menu-scroll {
  flex: 1;
  padding: 6px 0;
}

.side-menu {
  border-right: none;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #93a4c4;
  --el-menu-hover-bg-color: rgba(37, 99, 235, 0.14);
  --el-menu-active-color: #dbeafe;
}

.side-menu :deep(.el-menu-item),
.side-menu :deep(.el-sub-menu__title) {
  height: 42px;
  line-height: 42px;
  margin: 2px 12px;
  border-radius: 10px;
  font-size: 13.5px;
  transition: all 0.2s ease;
}

.side-menu :deep(.el-menu-item:hover),
.side-menu :deep(.el-sub-menu__title:hover) {
  background: rgba(37, 99, 235, 0.15);
  color: #e2e8ff;
}

.side-menu :deep(.el-sub-menu .el-menu-item) {
  height: 36px;
  line-height: 36px;
  margin: 1px 12px 1px 24px;
  font-size: 13px;
  min-width: 0;
}

.side-menu :deep(.el-menu-item.is-active) {
  color: #ffffff;
  background: linear-gradient(96deg, rgba(37, 99, 235, 0.58) 0%, rgba(13, 148, 136, 0.26) 100%);
  box-shadow: inset 0 0 0 1px rgba(96, 165, 250, 0.26), 0 10px 22px -16px rgba(37, 99, 235, 0.9);
}

.side-menu :deep(.el-menu-item.is-active)::before {
  content: '';
  position: absolute;
  left: 0;
  top: 26%;
  bottom: 26%;
  width: 3px;
  border-radius: 3px;
  background: linear-gradient(180deg, #93c5fd, #5eead4);
  box-shadow: 0 0 10px rgba(94, 234, 212, 0.9);
}

.side-menu :deep(.el-sub-menu__icon-arrow) {
  color: #5c729c;
}

.side-foot {
  padding: 12px 14px 16px;
}

.side-foot-card {
  padding: 13px 14px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.18), rgba(13, 148, 136, 0.1));
  border: 1px solid rgba(96, 165, 250, 0.18);
}

.side-foot-title {
  font-size: 11px;
  font-weight: 650;
  letter-spacing: 0.6px;
  color: #bfdbfe;
}

.side-foot-desc {
  margin-top: 3px;
  font-size: 10.5px;
  color: #7d8fb3;
  line-height: 1.5;
}

.side-foot-bar {
  margin-top: 10px;
  height: 5px;
  border-radius: 5px;
  background: rgba(148, 163, 184, 0.18);
  overflow: hidden;
}

.side-foot-bar i {
  display: block;
  width: 62%;
  height: 100%;
  border-radius: 5px;
  background: linear-gradient(90deg, #60a5fa, #5eead4);
  box-shadow: 0 0 10px rgba(94, 234, 212, 0.5);
}

.side-status {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 10px;
  letter-spacing: 1px;
  color: #5c729c;
}

.pulse {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #34d399;
  box-shadow: 0 0 0 0 rgba(52, 211, 153, 0.6);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(52, 211, 153, 0.5); }
  70% { box-shadow: 0 0 0 6px rgba(52, 211, 153, 0); }
  100% { box-shadow: 0 0 0 0 rgba(52, 211, 153, 0); }
}

.workspace {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.topbar {
  height: 60px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  margin-bottom: 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.74);
  border: 1px solid rgba(226, 232, 240, 0.9);
  backdrop-filter: blur(16px);
  box-shadow: 0 14px 34px -30px rgba(15, 23, 42, 0.25);
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.icon-btn {
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  border: 1px solid var(--line);
  background: #fff;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s ease;
}

.icon-btn:hover {
  color: var(--brand-2);
  border-color: #bfdbfe;
  box-shadow: 0 6px 16px -10px rgba(37, 99, 235, 0.6);
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.clock {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  line-height: 1.2;
}

.clock-time {
  font-family: 'JetBrains Mono', Consolas, monospace;
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.clock-date {
  font-size: 9.5px;
  letter-spacing: 0.8px;
  color: #94a3b8;
}

.role-pill {
  padding: 4px 11px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 550;
  color: var(--brand-2);
  background: var(--brand-soft);
  border: 1px solid #dbeafe;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: #fff;
  cursor: pointer;
  outline: none;
  transition: all 0.2s ease;
}

.user-chip:hover {
  border-color: #bfdbfe;
  box-shadow: 0 8px 20px -14px rgba(37, 99, 235, 0.7);
}

.user-name {
  font-size: 13px;
  font-weight: 550;
  color: #334155;
}

.content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 2px 4px 14px;
}

.page-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 4px 6px 2px;
  margin-bottom: 16px;
}

.page-kicker {
  font-size: 10px;
  letter-spacing: 3px;
  text-transform: uppercase;
  color: #94a3b8;
}

.page-kicker::before {
  content: '';
  display: inline-block;
  width: 16px;
  height: 1px;
  margin-right: 8px;
  vertical-align: middle;
  background: linear-gradient(90deg, #2563eb, transparent);
}

.page-title {
  margin: 6px 0 0;
  font-size: 26px;
  font-weight: 780;
  letter-spacing: 0.4px;
  color: #0f172a;
}

.page-desc {
  margin: 5px 0 0;
  font-size: 12.5px;
  color: var(--muted);
}

.heading-side {
  padding-bottom: 4px;
}

.live-pill {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 9.5px;
  font-weight: 600;
  letter-spacing: 1.6px;
  color: #059669;
  border: 1px solid #bbf7d0;
  background: #f0fdf4;
}

.live-pill .pulse {
  background: #10b981;
}

@media (max-width: 1100px) {
  .clock,
  .role-pill {
    display: none;
  }
}

@media (max-width: 820px) {
  .shell {
    padding: 8px;
    gap: 8px;
  }
  .sidebar {
    width: 78px;
  }
  .page-heading {
    display: none;
  }
  .topbar {
    margin-bottom: 10px;
  }
}
</style>