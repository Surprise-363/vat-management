import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/index.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/',
      component: () => import('@/layout/index.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/dashboard/index.vue'),
          meta: {
            title: '税务工作台',
            kicker: 'TAX COMMAND CENTER',
            desc: '销项、进项、转出与申报的关键指标',
            perm: 'vat:dashboard:view'
          }
        },
        {
          path: 'output/policies',
          name: 'OutputPolicies',
          component: () => import('@/views/output/policies/index.vue'),
          meta: {
            title: '保单与开票',
            kicker: 'OUTPUT VAT',
            desc: '保费价税分离、蓝票开具与免税业务处理',
            perm: 'vat:output:list'
          }
        },
        {
          path: 'output/invoices',
          name: 'OutputInvoices',
          component: () => import('@/views/output/invoices/index.vue'),
          meta: {
            title: '销项发票',
            kicker: 'SALES INVOICES',
            desc: '销项发票池、红冲与税局回执',
            perm: 'vat:output:list'
          }
        },
        {
          path: 'input/invoices',
          name: 'InputInvoices',
          component: () => import('@/views/input/invoices/index.vue'),
          meta: {
            title: '进项发票',
            kicker: 'INPUT VAT',
            desc: '手续费、理赔外购服务与费用类进项',
            perm: 'vat:input:list'
          }
        },
        {
          path: 'input/transfers',
          name: 'InputTransfers',
          component: () => import('@/views/input/transfers/index.vue'),
          meta: {
            title: '进项转出',
            kicker: 'TRANSFER-OUT',
            desc: '费控、收付费推送与手工调整',
            perm: 'vat:transfer:list'
          }
        },
        {
          path: 'filing',
          name: 'Filing',
          component: () => import('@/views/filing/index.vue'),
          meta: {
            title: '申报台账',
            kicker: 'VAT RETURN',
            desc: '申报表生成、提交与缴款',
            perm: 'vat:filing:list'
          }
        },
        {
          path: 'recon',
          name: 'Recon',
          component: () => import('@/views/recon/index.vue'),
          meta: {
            title: '对账中心',
            kicker: 'RECONCILIATION',
            desc: '销项、进项、转出与申报表三方勾稽',
            perm: 'vat:recon:view'
          }
        },
        {
          path: 'source',
          name: 'SourceIngestion',
          component: () => import('@/views/source/index.vue'),
          meta: {
            title: '数据接入',
            kicker: 'DATA INGESTION',
            desc: '核心、理赔、佣金、收付费源事件与开票请求',
            perm: 'vat:source:list'
          }
        },
        {
          path: 'batch',
          name: 'BatchCenter',
          component: () => import('@/views/batch/index.vue'),
          meta: {
            title: '批处理中心',
            kicker: 'BATCH OPERATIONS',
            desc: '作业定义、手动触发、Cron 调度与执行日志',
            perm: 'vat:batch:list'
          }
        },
        {
          path: 'tax-bureau',
          name: 'TaxBureau',
          component: () => import('@/views/taxbureau/index.vue'),
          meta: {
            title: '税局通道',
            kicker: 'TAX BUREAU GATEWAY',
            desc: '开票、查验、申报、缴款适配器与调用日志',
            perm: 'vat:taxbureau:view'
          }
        },
        {
          path: 'config',
          name: 'Config',
          component: () => import('@/views/config/index.vue'),
          meta: {
            title: '基础配置',
            kicker: 'TAX MASTER DATA',
            desc: '税率、税收分类编码与纳税主体',
            perm: 'vat:config:list'
          }
        },
        {
          path: 'system/users',
          name: 'SystemUsers',
          component: () => import('@/views/system/users/index.vue'),
          meta: {
            title: '用户管理',
            kicker: 'TEAM',
            desc: '系统账号与角色分配',
            perm: 'system:user:list'
          }
        },
        {
          path: 'system/roles',
          name: 'SystemRoles',
          component: () => import('@/views/system/roles/index.vue'),
          meta: {
            title: '角色权限',
            kicker: 'ACCESS',
            desc: '权限点与数据可见范围',
            perm: 'system:role:list'
          }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/error/404.vue'),
      meta: { title: '页面不存在' }
    }
  ]
})

router.beforeEach(async (to) => {
  const store = useUserStore()
  document.title = `${to.meta.title || 'VAT Manager'} · 增值税管理系统`
  if (to.path === '/login') {
    return store.accessToken ? '/' : true
  }
  if (!store.accessToken) {
    return '/login'
  }
  if (!store.loaded) {
    try {
      await store.loadProfile()
    } catch {
      store.reset()
      return '/login'
    }
  }
  const perm = to.meta.perm as string | undefined
  if (perm && !store.hasPerm(perm)) {
    ElMessage.warning('没有权限访问该页面')
    return '/dashboard'
  }
  return true
})

export default router