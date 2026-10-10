import assert from 'node:assert/strict'
import {createRequire} from 'node:module'
const require = createRequire(import.meta.url)
const {chromium} = require(require.resolve('playwright', {paths: [process.env.HK_BROWSER_TEST_MODULES || process.cwd()]}))
const origin = process.env.HK_WORKFLOW_TEST_ORIGIN || 'http://localhost:9307'
const resource = {systems: [{systemId: 1, code: 'system', name: '系统', menus: [{menuId: 1, name: '工作流管理', pages: [
  {pageId: 10, name: '任务中心', path: 'workflow/tasks', routeName: 'workflow-tasks', btns: [{btnId: 1, name: '查询'}], columns: [
    {columnId: 10, code: 'title', name: '申请标题', dataType: 'STRING'},
    {columnId: 11, code: 'businessType', name: '业务类型', dataType: 'STRING'},
    {columnId: 12, code: 'taskName', name: '当前节点', dataType: 'STRING'},
    {columnId: 13, code: 'applicantName', name: '申请人', dataType: 'STRING'},
    {columnId: 14, code: 'assignee', name: '办理人', dataType: 'STRING'},
    {columnId: 15, code: 'status', name: '状态', dataType: 'ENUM'},
    {columnId: 16, code: 'applicationVersion', name: '数据版本', dataType: 'NUMBER'},
    {columnId: 17, code: 'taskId', name: '任务标识', dataType: 'STRING'},
    {columnId: 18, code: 'applicationId', name: '申请标识', dataType: 'STRING'},
    {columnId: 19, code: 'businessId', name: '业务标识', dataType: 'STRING'}
  ]},
  {pageId: 11, name: '我的申请', path: 'workflow/applications', routeName: 'workflow-applications', btns: [{btnId: 2, name: '查询'}], columns: [
    {columnId: 21, code: 'businessType', name: '业务类型', dataType: 'ENUM'},
    {columnId: 22, code: 'status', name: '状态', dataType: 'ENUM'},
    {columnId: 23, code: 'version', name: '数据版本', dataType: 'NUMBER'},
    {columnId: 25, code: 'applicationId', name: '申请标识', dataType: 'STRING'},
    {columnId: 26, code: 'businessId', name: '业务标识', dataType: 'STRING'}
  ]},
  {pageId: 13, name: '事件投递', path: 'workflow/outbox', routeName: 'workflow-outbox', btns: [], columns: [
    {columnId: 24, code: 'status', name: '投递状态', dataType: 'ENUM'},
    {columnId: 27, code: 'id', name: '发件箱标识', dataType: 'NUMBER'},
    {columnId: 28, code: 'applicationId', name: '申请标识', dataType: 'STRING'},
    {columnId: 29, code: 'eventId', name: '事件标识', dataType: 'STRING'}
  ]},
  {pageId: 12, name: '发起流程', path: 'workflow/start', routeName: 'workflow-start', btns: [{btnId: 3, name: '提交申请'}], columns: [
    {columnId: 1, code: 'definitionName', name: '流程定义', dataType: 'STRING'},
    {columnId: 2, code: 'businessType', name: '业务类型', dataType: 'STRING'}
  ]}
]}]}]}
const detail = {
  applicationId: '20', businessType: 'LEAVE', businessId: 'leave-20', title: '请假申请',
  status: 'APPROVING', applicantId: '1', applicantName: 'admin', formVersionNo: 1, processVersionNo: 1,
  formSchema: {fields: []}, detailLayout: {}, data: {}, displayData: {}, fieldPermissions: {}, timeline: [], version: 4,
  currentTasks: [{taskId: 'one', nodeCode: 'approval', assignee: '100', assigneeName: 'luogu'}],
  actionableTaskId: 'one', availableActions: ['APPROVE', 'TRANSFER']
}
let currentDetail = detail
let todoRequests = 0, staleTask = false
const submissions = [], contextTasks = [], errors = []
const taskQueries = []
const enumRequests = []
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
  else if (path.endsWith('/application/20/detail')) {
    const taskId = url.searchParams.get('taskId')
    contextTasks.push(taskId)
    result.data = taskId === 'two' && currentDetail.actionableTaskId ? {...currentDetail, actionableTaskId: 'two'} : currentDetail
  } else if (path.endsWith('/task/action')) {
    submissions.push(request.postDataJSON())
    currentDetail = {...detail, status: 'APPROVED', version: 5, currentTasks: [], actionableTaskId: null, availableActions: []}
    result.data = {applicationId: '20', status: 'APPROVED', version: 5}
  } else if (path.endsWith('/task/todo')) {
    taskQueries.push(Object.fromEntries(url.searchParams))
    todoRequests++
    result = {code: 200, total: staleTask ? 0 : 1, rows: staleTask ? [] : [{applicationId: '20', taskId: 'two', nodeCode: 'approval', title: '请假申请', businessType: 'LEAVE', taskName: '审批', status: 'APPROVING', assignee: '100', assigneeName: 'luogu', applicationVersion: 4}]}
  } else if (path.endsWith('/task/done')) {
    result = {code: 200, total: 1, rows: [{applicationId: '20', taskId: 'completed', nodeCode: 'approval', title: '已办申请', businessType: 'LEAVE', taskName: '审批', status: 'APPROVED', assignee: '100', assigneeName: 'luogu', applicationVersion: 5}]}
  } else if (path.endsWith('/application/my/list')) {
    result = {code: 200, total: 1, rows: [{applicationId: '20', businessId: 'internal-business-20', businessType: 'LEAVE', status: 'APPROVED', version: 5}]}
  } else if (path.endsWith('/outbox/list')) {
    result = {code: 200, total: 1, rows: [{id: 1, applicationId: '20', eventId: 'internal-event-20', status: 'COMPLETED'}]}
  } else if (path.endsWith('/process-design/published')) {
    result.data = [{id: '200', definitionId: '100', definitionName: '请假流程', definitionCode: 'LEAVE', businessType: 'LEAVE', versionNo: 1, formVersionId: '201', formVersionNo: 1, status: 'PUBLISHED'}]
  } else if (path.endsWith('/form/versions/201')) {
    result.data = {id: '201', formSchemaJson: '{"fields":[]}', layoutJson: '{}'}
  } else if (path.includes('/common/getEnumByName/')) {
    enumRequests.push(path)
    const enumName = path.split('/').at(-1)
    result.data = enumName === 'WorkflowApplicationStatusEnum'
      ? [{label: '审批中', value: 'APPROVING'}, {label: '已通过', value: 'APPROVED'}]
      : enumName === 'WorkflowOutboxStatus'
        ? [{label: '已完成', value: 'COMPLETED'}]
        : [{label: '请假', value: 'LEAVE'}]
  }
  await route.fulfill({json: result})
})
try {
  await page.goto(`${origin}/hk/workflow/applications/20`)
  await page.waitForLoadState('networkidle')
  await page.locator('.workflow-approval-event__person').filter({hasText: 'luogu'}).waitFor()
  assert.equal(await page.locator('.workflow-application-summary').getByText('申请编号', {exact: true}).count(), 0)
  assert.equal(await page.locator('.workflow-application-summary').getByText('20', {exact: true}).count(), 0)
  await page.getByRole('button', {name: '办理', exact: true}).click()
  await page.locator('.system-dialog-panel').waitFor()
  await page.getByRole('button', {name: '确认提交', exact: true}).click()
  await page.getByText('已通过', {exact: true}).waitFor()
  assert.equal(await page.locator('.workflow-approval-event--pending').count(), 0)
  assert.equal(await page.locator('.system-dialog-panel').count(), 0)
  assert.equal(submissions[0].applicationId, '20')
  assert.equal(submissions[0].taskId, 'one')
  assert.equal(submissions[0].expectedVersion, 4)
  assert.equal(submissions[0].action, 'APPROVE')
  assert.equal(submissions[0].actionId.length, 36)
  assert.ok(contextTasks.includes('one'))
  currentDetail = {...detail, actionableTaskId: null, availableActions: []}
  await page.reload()
  await page.waitForLoadState('networkidle')
  assert.equal(await page.getByRole('button', {name: '办理', exact: true}).count(), 0)
  currentDetail = detail
  await page.goto(`${origin}/hk/workflow/tasks`)
  await page.waitForLoadState('networkidle')
  assert.equal(await page.getByRole('tab', {name: '待办', exact: true}).isVisible(), true)
  assert.equal(await page.getByRole('tab', {name: '已办', exact: true}).isVisible(), true)
  assert.equal(await page.locator('.system-dynamic-query-bar__field').count(), 3)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^luogu$/}).count(), 1)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^100$/}).count(), 0)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^请假$/}).count(), 1)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^审批中$/}).count(), 1)
  assert.equal(await page.getByRole('columnheader', {name: /数据版本|申请版本/}).count(), 0)
  assert.equal(await page.getByRole('columnheader', {name: /申请标识|任务标识|业务标识/}).count(), 0)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^(20|two)$/}).count(), 0)
  const filterBounds = await page.locator('.system-standard-filter-panel').boundingBox()
  const tabsBounds = await page.getByRole('tablist', {name: '任务类型'}).boundingBox()
  assert.ok(filterBounds.y + filterBounds.height <= tabsBounds.y)
  await page.getByPlaceholder('请输入申请标题').fill('采购')
  await page.getByRole('button', {name: '查询', exact: true}).click()
  await page.waitForLoadState('networkidle')
  assert.equal(taskQueries.at(-1).title, '采购')
  assert.equal(taskQueries.at(-1).pageNum, '1')
  await page.getByRole('tab', {name: '已办', exact: true}).click()
  await page.waitForLoadState('networkidle')
  assert.equal(await page.getByRole('tab', {name: '已办', exact: true}).getAttribute('aria-selected'), 'true')
  assert.equal(await page.getByRole('button', {name: '办理', exact: true}).count(), 0)
  await page.getByText('已办申请', {exact: true}).waitFor()
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^luogu$/}).count(), 1)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^已通过$/}).count(), 1)
  await page.goto(`${origin}/hk/workflow/applications`)
  await page.waitForLoadState('networkidle')
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^请假$/}).count(), 1)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^已通过$/}).count(), 1)
  assert.equal(await page.getByRole('columnheader', {name: /数据版本|申请版本/}).count(), 0)
  assert.equal(await page.getByRole('columnheader', {name: /申请标识|业务标识/}).count(), 0)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^(20|internal-business-20)$/}).count(), 0)
  await page.goto(`${origin}/hk/workflow/outbox`)
  await page.waitForLoadState('networkidle')
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^已完成$/}).count(), 1)
  assert.equal(await page.getByRole('columnheader', {name: /发件箱标识|申请标识|事件标识/}).count(), 0)
  assert.equal(await page.locator('.workflow-table tbody td').filter({hasText: /^(1|20|internal-event-20)$/}).count(), 0)
  assert.ok(enumRequests.every(path => path.startsWith('/workflow/common/')))
  await page.goto(`${origin}/hk/workflow/tasks`)
  await page.waitForLoadState('networkidle')
  await page.getByRole('tab', {name: '待办', exact: true}).click()
  await page.waitForLoadState('networkidle')
  await page.getByRole('button', {name: '办理', exact: true}).click()
  await page.locator('.system-dialog-panel').waitFor()
  await page.getByRole('button', {name: '确认提交', exact: true}).click()
  await page.waitForLoadState('networkidle')
  assert.equal(submissions[1].taskId, 'two')
  assert.ok(contextTasks.includes('two'))
  await page.goto(`${origin}/hk/workflow/start`)
  await page.waitForLoadState('networkidle')
  assert.equal(await page.getByRole('tab', {name: '全部', exact: true}).isVisible(), true)
  assert.equal(await page.locator('.workflow-start-card').isVisible(), true)
  await page.locator('.workflow-start-card').click()
  await page.getByRole('button', {name: '返回流程列表', exact: true}).waitFor()
  await page.getByRole('button', {name: '提交申请', exact: true}).waitFor()
  await page.getByRole('button', {name: '返回流程列表', exact: true}).click()
  await page.locator('.workflow-start-card').waitFor()
  currentDetail = {...detail, actionableTaskId: null, availableActions: []}
  await page.goto(`${origin}/hk/workflow/tasks`)
  await page.waitForLoadState('networkidle')
  const requestsBefore = todoRequests
  staleTask = true
  await page.getByRole('button', {name: '办理', exact: true}).click()
  await page.getByText('当前任务已结束、已转交或不属于当前用户，列表已刷新', {exact: true}).waitFor()
  assert.equal(todoRequests, requestsBefore + 1)
  assert.equal(await page.getByRole('button', {name: '办理', exact: true}).count(), 0)
  assert.equal(submissions.length, 2)
  assert.deepEqual(errors, [])
  console.log(JSON.stringify({result: 'passed', detailApproval: true, hiddenWithoutEligibility: true, taskCenterSelectedTask: true, taskTabs: true, startNavigationWithoutButtonGrants: true, staleTaskRefreshed: true, submissions: submissions.length}))
} catch (cause) {
  console.error(JSON.stringify({errors, contextTasks, text: await page.locator('body').innerText()}))
  throw cause
} finally { await browser.close() }
