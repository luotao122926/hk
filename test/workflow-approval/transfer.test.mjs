import assert from 'node:assert/strict'
import {createRequire} from 'node:module'

const require = createRequire(import.meta.url)
const {chromium} = require(require.resolve('playwright', {paths: [process.env.HK_BROWSER_TEST_MODULES || process.cwd()]}))
const origin = process.env.HK_WORKFLOW_TEST_ORIGIN || 'http://localhost:9307'
const resource = {systems: [{systemId: 1, code: 'system', name: '系统', menus: [{menuId: 1, name: '工作流管理', pages: [
  {pageId: 10, name: '任务中心', path: 'workflow/tasks', routeName: 'workflow-tasks', btns: [], columns: [
    {columnId: 1, code: 'title', name: '申请标题', dataType: 'STRING'}
  ]},
  {pageId: 11, name: '我的申请', path: 'workflow/applications', routeName: 'workflow-applications', btns: [], columns: []}
]}]}]}
const detail = {applicationId: '20', title: '采购转审测试', businessType: 'PURCHASE', businessId: 'PO-20',
  status: 'APPROVING', applicantId: '1', applicantName: 'admin', formVersionNo: 1, processVersionNo: 1,
  formSchema: {fields: []}, detailLayout: {}, data: {}, displayData: {}, fieldPermissions: {}, timeline: [], version: 4,
  currentTasks: [{taskId: 'task-one', nodeCode: 'approval', assignee: '100', assigneeName: 'luogu'}],
  actionableTaskId: 'task-one', availableActions: ['TRANSFER']}
let currentDetail = detail
const submissions = [], userQueries = [], errors = []
const browser = await chromium.launch({headless: true, channel: 'msedge'})
const context = await browser.newContext({viewport: {width: 1440, height: 900}})
await context.addInitScript(resource => {
  sessionStorage.setItem('hk-next-profile', JSON.stringify({userId: 100, userName: 'luogu'}))
  sessionStorage.setItem('hk-next-current-tenant-id', '1')
  sessionStorage.setItem('hk-next-permission-resource', JSON.stringify(resource))
  sessionStorage.setItem('hk-next-permission-resource-owner', '100')
  sessionStorage.setItem('hk-next-permission-resource-expires-at', String(Date.now() + 600000))
  document.cookie = 'hk-next-access-token=local-test; path=/'
}, resource)
const page = await context.newPage()
page.on('pageerror', error => errors.push(error.message))
await page.route('**/hk/api/**', async route => {
  const request = route.request(), url = new URL(request.url()), path = url.pathname.replace('/hk/api', '')
  let result = {code: 200, data: []}
  if (path.endsWith('/permission/resource')) result.data = resource
  else if (path.endsWith('/application/20/detail')) result.data = currentDetail
  else if (path.endsWith('/user/options')) {
    userQueries.push(Object.fromEntries(url.searchParams))
    result.data = {rows: [{value: 200, label: '接收人 B'}, {value: 1, label: 'admin'}], pageNum: 1, pageSize: 10, total: 2, hasMore: false}
  } else if (path.endsWith('/task/action')) {
    submissions.push(request.postDataJSON())
    currentDetail = {...detail, version: 5, actionableTaskId: null, availableActions: [],
      currentTasks: [{taskId: 'task-one', nodeCode: 'approval', assignee: '200', assigneeName: '接收人 B'}],
      timeline: [{action: 'TRANSFER', taskId: 'task-one', nodeCode: 'approval', operatorId: '100',
        operatorName: 'luogu', comment: submissions.at(-1).comment, occurredAt: '2026-10-09 12:00:00'}]}
    result.data = {applicationId: '20', status: 'APPROVING', version: 5}
  } else if (path.endsWith('/task/todo') || path.endsWith('/task/done')) {
    const rows = path.endsWith('/task/done') || currentDetail.actionableTaskId ? [{applicationId: '20', taskId: 'task-one',
      title: '采购转审测试', taskName: '审批', status: 'APPROVING', applicationVersion: currentDetail.version}] : []
    result = {code: 200, total: rows.length, rows}
  }
  await route.fulfill({json: result})
})

async function selectTarget() {
  await page.locator('.system-dialog-field').filter({has: page.getByText('转审人', {exact: true})}).locator('.system-select__trigger').click()
  await page.getByRole('option', {name: '接收人 B', exact: true}).click()
}

try {
  await page.goto(`${origin}/hk/workflow/applications/20`)
  await page.waitForLoadState('networkidle')
  await page.getByRole('button', {name: '办理', exact: true}).click()
  const dialog = page.locator('.system-dialog-panel')
  await dialog.waitFor()
  await page.getByRole('button', {name: '确认提交', exact: true}).click()
  await page.getByText('请选择一位转审人', {exact: true}).waitFor()
  assert.equal(submissions.length, 0)
  await page.getByRole('button', {name: '确认', exact: true}).click()
  await selectTarget()
  await dialog.locator('textarea').fill('请 B 继续审核')
  await page.getByRole('button', {name: '确认提交', exact: true}).click()
  await dialog.waitFor({state: 'detached'})
  await page.locator('.workflow-approval-event__person').filter({hasText: '接收人 B'}).waitFor()
  assert.equal(submissions[0].action, 'TRANSFER')
  assert.deepEqual(submissions[0].targetUserIds, ['200'])
  assert.equal(submissions[0].taskId, 'task-one')
  assert.equal(submissions[0].applicationId, '20')
  assert.equal(submissions[0].expectedVersion, 4)
  assert.equal(submissions[0].comment, '请 B 继续审核')
  assert.equal(submissions[0].actionId.length, 36)
  assert.equal(await page.getByRole('button', {name: '办理', exact: true}).count(), 0)
  await page.getByText('审批人 · 已转审', {exact: true}).waitFor()
  assert.deepEqual(userQueries.map(query => query.pageNum), ['1'])
  await page.goto(`${origin}/hk/workflow/tasks`)
  await page.waitForLoadState('networkidle')
  await page.getByText('当前没有待办记录', {exact: true}).waitFor()
  await page.getByRole('tab', {name: '已办', exact: true}).click()
  await page.getByText('采购转审测试', {exact: true}).waitFor()

  currentDetail = {...detail, availableActions: ['APPROVE', 'TRANSFER']}
  await page.getByRole('tab', {name: '待办', exact: true}).click()
  await page.getByRole('button', {name: '办理', exact: true}).click()
  await dialog.waitFor()
  await dialog.locator('.system-select__trigger').first().click()
  await page.getByRole('option', {name: '转审', exact: true}).click()
  await selectTarget()
  await dialog.locator('.system-select__trigger').first().click()
  await page.getByRole('option', {name: '同意', exact: true}).click()
  assert.equal(await dialog.getByText('转审人', {exact: true}).count(), 0)
  await dialog.locator('.system-select__trigger').first().click()
  await page.getByRole('option', {name: '转审', exact: true}).click()
  assert.equal(await dialog.getByText('请选择人员', {exact: true}).isVisible(), true)
  await selectTarget()
  await page.getByRole('button', {name: '确认提交', exact: true}).click()
  await dialog.waitFor({state: 'detached'})
  assert.deepEqual(submissions[1].targetUserIds, ['200'])

  currentDetail = {...detail, availableActions: ['APPROVE']}
  await page.goto(`${origin}/hk/workflow/applications/20`)
  await page.waitForLoadState('networkidle')
  await page.getByRole('button', {name: '办理', exact: true}).click()
  await dialog.waitFor()
  await dialog.locator('.system-select__trigger').first().click()
  assert.equal(await page.getByRole('option', {name: '转审', exact: true}).count(), 0)
  assert.deepEqual(errors, [])
  console.log(JSON.stringify({result: 'passed', detailTransferOnly: true, taskCenterTransfer: true,
    requiresOneTarget: true, payload: true, permissionActions: true, targetReset: true, refreshedAfterTransfer: true}))
} catch (cause) {
  console.error(JSON.stringify({errors, submissions, text: await page.locator('body').innerText()}))
  throw cause
} finally {
  await browser.close()
}
