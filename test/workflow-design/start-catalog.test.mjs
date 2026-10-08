import assert from 'node:assert/strict'
import {createRequire} from 'node:module'
import {tmpdir} from 'node:os'
import {join} from 'node:path'
const require = createRequire(import.meta.url)
const {chromium} = require(require.resolve('playwright', {paths: [process.env.HK_BROWSER_TEST_MODULES || process.cwd()]}))
const origin = process.env.HK_WORKFLOW_TEST_ORIGIN || 'http://127.0.0.1:9318'
const definitionId = '1976259152535138301'
const processId = '1976259152535138305'
const formId = '1976259152535138303'
const definition = {id: definitionId, businessType: 'LEAVE', definitionCode: 'LEAVE_FLOW', definitionName: '请假审批', extensionService: 'system', icon: 'calendar', status: '0', version: 0}
const versions = [
  {id: processId, definitionId, definitionName: '请假审批', definitionCode: 'LEAVE_FLOW', businessType: 'LEAVE', icon: 'calendar', versionNo: 2, formVersionId: formId, formVersionNo: 3, versionStatus: 'PUBLISHED'},
  {id: '1976259152535138304', definitionId, definitionName: '请假审批', definitionCode: 'LEAVE_FLOW', businessType: 'LEAVE', icon: 'calendar', versionNo: 1, formVersionId: '1976259152535138302', formVersionNo: 2, versionStatus: 'PUBLISHED'},
  {id: 301, definitionId: 31, definitionName: '采购申请', definitionCode: 'BUY_FLOW', businessType: 'PURCHASE', icon: 'cart', versionNo: 1, formVersionId: 103, formVersionNo: 1, versionStatus: 'PUBLISHED'}
]
const pages = [{pageId: 1, path: 'workflow/start', routeName: 'workflow-start', name: '发起流程'}, {pageId: 2, path: 'workflow/business-types', routeName: 'workflow-business-types', name: '流程定义'}].map(page => ({...page, btns: [], columns: ['businessType', 'definitionName', 'definitionCode', 'versionNo', 'formVersionNo', 'extensionService', 'icon', 'status'].map((code, index) => ({code, name: code, columnId: index + 1, dataType: 'STRING', orderNum: index}))}))
const resource = {systems: [{systemId: 1, code: 'system', name: '系统', systemType: '0', menus: [{menuId: 1, name: '工作流管理', pages}]}]}
const browser = await chromium.launch({headless: true, channel: 'msedge'})
const context = await browser.newContext({viewport: {width: 1440, height: 900}})
await context.addInitScript(resource => {
  sessionStorage.setItem('hk-next-profile', JSON.stringify({userId: 1, userName: 'test'}))
  sessionStorage.setItem('hk-next-current-tenant-id', '1')
  sessionStorage.setItem('hk-next-permission-resource', JSON.stringify(resource))
  sessionStorage.setItem('hk-next-permission-resource-owner', '1')
  sessionStorage.setItem('hk-next-permission-resource-expires-at', String(Date.now() + 600000))
  document.cookie = 'hk-next-access-token=local-test; path=/'
}, resource)
const page = await context.newPage(), errors = [], requests = []
page.on('pageerror', error => errors.push(error.message))
await page.route('**/hk/api/**', async route => {
  const request = route.request(), path = new URL(request.url()).pathname.replace('/hk/api', '')
  requests.push({path, method: request.method()})
  let result = {code: 200, data: []}
  if (path.endsWith('/permission/resource')) result.data = resource
  else if (path.endsWith('/process-design/published')) result.data = versions.map(version => version.definitionId === definition.id ? {...version, icon: definition.icon} : version)
  else if (path.endsWith('/business-definition/list')) result = {code: 200, rows: [definition], total: 1}
  else if (path.endsWith('/business-definition') && request.method() === 'PUT') { Object.assign(definition, request.postDataJSON()); result.data = true }
  else if (path.includes('/form/')) result = path === `/workflow/form/versions/${formId}`
    ? {code: 200, data: {id: formId, formSchemaJson: JSON.stringify({fields: [{key: 'reason', label: '请假事由', dataType: 'STRING', component: 'input'}]}), layoutJson: JSON.stringify({fill: {columns: 2, items: [{key: 'reason', span: 1}]}})}}
    : {code: 500, msg: '表单版本不存在'}
  else if (path.includes('/getEnumByName/WorkflowExtensionService')) result.data = [{value: 'system', label: '系统服务'}]
  else if (path.includes('/getEnumByName/') || path.endsWith('/common/enums')) result.data = [{value: 'LEAVE', label: '假勤'}, {value: 'PURCHASE', label: '财务'}]
  await route.fulfill({json: result})
})
try {
  await page.goto(`${origin}/hk/workflow/start`)
  await page.waitForLoadState('networkidle')
  assert.equal(await page.locator('.workflow-start-card').count(), 2, '同一定义只展示一个入口')
  await page.getByRole('tab', {name: '财务', exact: true}).click()
  assert.equal(await page.locator('.workflow-start-card').count(), 1)
  assert.equal(await page.locator('.workflow-start-card').textContent(), '采购申请')
  await page.getByRole('tab', {name: '全部', exact: true}).click()
  await page.getByRole('textbox', {name: '搜索流程'}).fill('请假')
  assert.equal(await page.locator('.workflow-start-card').count(), 1)
  await page.getByRole('button', {name: '请假审批', exact: true}).click()
  await page.getByText('请假审批 · 选择流程版本', {exact: true}).waitFor()
  await page.getByRole('button', {name: '开始填写', exact: true}).click()
  await page.getByText('请假事由', {exact: true}).waitFor()
  assert.equal(new URL(page.url()).searchParams.get('processVersionId'), processId, '流程路由保留完整雪花标识')
  assert.equal(requests.find(request => request.path.includes('/form/'))?.path, `/workflow/form/versions/${formId}`, '表单详情请求保留完整雪花标识')
  assert.equal(requests.filter(request => request.path.includes('/form/') && !request.path.endsWith('/published-versions')).length, 1, '表单只加载一次')
  await page.reload()
  await page.getByText('请假事由', {exact: true}).waitFor()
  assert.equal(requests.filter(request => request.path === `/workflow/form/versions/${formId}`).length, 2, '刷新后仍使用精确绑定标识')
  await page.getByRole('button', {name: '返回流程列表', exact: true}).click()
  await page.goto(`${origin}/hk/workflow/business-types`)
  await page.waitForLoadState('networkidle')
  await page.getByRole('button', {name: '编辑', exact: true}).click()
  await page.getByRole('textbox', {name: '自定义流程图标', exact: true}).fill('🌴')
  await page.getByRole('button', {name: '保存', exact: true}).click()
  await page.waitForLoadState('networkidle')
  assert.equal(definition.icon, '🌴')
  await page.goto(`${origin}/hk/workflow/start`)
  await page.waitForLoadState('networkidle')
  assert.ok((await page.getByRole('button', {name: '请假审批', exact: true}).textContent()).includes('🌴'))
  const screenshot = join(tmpdir(), 'hk-workflow-start-catalog.png')
  await page.screenshot({path: screenshot})
  await page.setViewportSize({width: 390, height: 844})
  assert.equal(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth), true)
  await page.getByRole('textbox', {name: '搜索流程'}).fill('不存在的流程')
  await page.getByText('没有匹配的流程', {exact: true}).waitFor()
  assert.deepEqual(errors, [])
  console.log(JSON.stringify({result: 'passed', screenshot, groupedDefinitions: 2, formRequests: 2, exactSnowflakeIds: true, reload: true, iconPersistence: true}))
} finally { await browser.close() }
