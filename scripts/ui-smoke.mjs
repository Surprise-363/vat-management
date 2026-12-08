import { createRequire } from 'node:module'
import { fileURLToPath } from 'node:url'
import fs from 'node:fs'
import path from 'node:path'

const require = createRequire(new URL('../frontend/package.json', import.meta.url))
const { chromium } = require('playwright-core')
const BASE = process.env.UI_BASE || 'http://127.0.0.1:5175'
const projectRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const shotDir = path.join(projectRoot, 'docs', 'screenshots')
fs.mkdirSync(shotDir, { recursive: true })

function findChrome() {
  if (process.env.CHROME_PATH && fs.existsSync(process.env.CHROME_PATH)) return process.env.CHROME_PATH
  const cacheRoot = path.join(process.env.LOCALAPPDATA || '', 'ms-playwright')
  if (cacheRoot && fs.existsSync(cacheRoot)) {
    for (const dir of fs.readdirSync(cacheRoot).filter((d) => d.startsWith('chromium-'))) {
      const candidate = path.join(cacheRoot, dir, 'chrome-win64', 'chrome.exe')
      if (fs.existsSync(candidate)) return candidate
    }
  }
  const candidates = [
    'C:/Program Files/Google/Chrome/Application/chrome.exe',
    'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe'
  ]
  return candidates.find((p) => fs.existsSync(p))
}

const exe = findChrome()
if (!exe) {
  console.error('未找到 Chromium/Chrome/Edge，请通过 CHROME_PATH 指定浏览器路径')
  process.exit(1)
}

const consoleErrors = []
const pageErrors = []
const failedRequests = []

const pages = [
  { path: '/dashboard', title: '税务工作台', shot: 'dashboard' },
  { path: '/output/policies', title: '保单与开票', shot: 'policies' },
  { path: '/output/invoices', title: '销项发票', shot: 'sales-invoices' },
  { path: '/input/invoices', title: '进项发票', shot: 'input-invoices' },
  { path: '/input/transfers', title: '进项转出', shot: 'transfers' },
  { path: '/filing', title: '申报台账', shot: 'filing' },
  { path: '/recon', title: '对账中心', shot: 'recon' },
  { path: '/source', title: '数据接入', shot: 'source' },
  { path: '/batch', title: '批处理中心', shot: 'batch' },
  { path: '/tax-bureau', title: '税局通道', shot: 'taxbureau' },
  { path: '/config', title: '基础配置', shot: 'config' },
  { path: '/system/users', title: '用户管理', shot: 'users' },
  { path: '/system/roles', title: '角色权限', shot: 'roles' }
]

const browser = await chromium.launch({ executablePath: exe, headless: true, args: ['--no-sandbox'] })
const context = await browser.newContext({ viewport: { width: 1440, height: 900 }, deviceScaleFactor: 1 })
const page = await context.newPage()

page.on('console', (msg) => {
  if (msg.type() === 'error') consoleErrors.push(msg.text())
})
page.on('pageerror', (err) => pageErrors.push(err.message))
page.on('requestfailed', (req) => {
  const url = req.url()
  if (!url.includes('favicon')) failedRequests.push(`${req.method()} ${url} · ${req.failure()?.errorText}`)
})

try {
  await page.goto(`${BASE}/login`, { waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(700)
  await page.screenshot({ path: path.join(shotDir, 'login.png'), fullPage: true })
  console.log('PASS  登录页渲染')

  await page.locator('input[placeholder="用户名"]').fill('admin')
  await page.locator('input[placeholder="密码"]').fill('admin123')
  await page.locator('button:has-text("进入工作台")').click()
  await page.waitForURL('**/dashboard', { timeout: 15000 })
  await page.waitForTimeout(1200)
  console.log('PASS  登录成功，进入工作台')

  for (const item of pages) {
    await page.goto(`${BASE}${item.path}`, { waitUntil: 'domcontentloaded' })
    await page.waitForTimeout(1000)
    const text = await page.locator('body').innerText()
    if (!text.includes(item.title)) throw new Error(`${item.path} 未找到标题「${item.title}」`)
    await page.screenshot({ path: path.join(shotDir, `${item.shot}.png`), fullPage: true })
    console.log(`PASS  ${item.path} · ${item.title}`)
  }

  await page.goto(`${BASE}/output/policies`, { waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(800)
  await page.locator('button:has-text("新增保单")').click()
  await page.waitForTimeout(500)
  if (!(await page.locator('text=新增保单').count())) throw new Error('新增保单弹窗未打开')
  await page.screenshot({ path: path.join(shotDir, 'policy-dialog.png'), fullPage: true })
  await page.locator('button:has-text("取消")').last().click()
  console.log('PASS  新增保单弹窗')

  await page.goto(`${BASE}/input/transfers`, { waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(900)
  await page.locator('button:has-text("模拟收付费")').click()
  await page.waitForTimeout(500)
  if (!(await page.locator('text=按比例应转出').count())) throw new Error('收付费推送弹窗未打开')
  await page.screenshot({ path: path.join(shotDir, 'payment-dialog.png'), fullPage: true })
  await page.locator('button:has-text("取消")').last().click()
  console.log('PASS  收付费推送弹窗')

  await page.goto(`${BASE}/config`, { waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(800)
  await page.locator('.el-tabs__item:has-text("税收分类编码")').click()
  await page.waitForTimeout(400)
  await page.screenshot({ path: path.join(shotDir, 'config-codes.png'), fullPage: true })
  await page.locator('.el-tabs__item:has-text("规则与日历")').click()
  await page.waitForTimeout(500)
  await page.screenshot({ path: path.join(shotDir, 'config-advanced.png'), fullPage: true })
  console.log('PASS  配置页签切换')

  await page.goto(`${BASE}/filing`, { waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(900)
  await page.locator('button:has-text("详情")').first().click()
  await page.waitForTimeout(900)
  const detailText = await page.locator('body').innerText()
  if (!detailText.includes('申报表主表与附表')) throw new Error('申报表详情未加载主表/附表')
  await page.screenshot({ path: path.join(shotDir, 'filing-forms.png'), fullPage: true })
  await page.locator('button:has-text("关闭")').last().click()
  console.log('PASS  申报表主表+附表详情')

  await page.goto(`${BASE}/batch`, { waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(800)
  await page.locator('button:has-text("运行")').first().click()
  await page.waitForTimeout(400)
  if (!(await page.locator('text=运行批处理').count())) throw new Error('批处理运行确认框未打开')
  await page.locator('button:has-text("取消")').last().click()
  console.log('PASS  批处理运行确认')
} catch (e) {
  console.error('FAIL ', e.message)
  await page.screenshot({ path: path.join(shotDir, 'failure.png'), fullPage: true }).catch(() => {})
  process.exitCode = 1
} finally {
  console.log(`\nCONSOLE_ERRORS ${consoleErrors.length}`)
  consoleErrors.slice(0, 10).forEach((e) => console.log('  console:', e))
  console.log(`PAGE_ERRORS ${pageErrors.length}`)
  pageErrors.slice(0, 10).forEach((e) => console.log('  page:', e))
  console.log(`FAILED_REQUESTS ${failedRequests.length}`)
  failedRequests.slice(0, 10).forEach((e) => console.log('  request:', e))
  if (consoleErrors.length || pageErrors.length || failedRequests.length) process.exitCode = 1
  await browser.close()
}