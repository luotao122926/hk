import assert from 'node:assert/strict'
import {createRequire} from 'node:module'
import {tmpdir} from 'node:os'
import {join} from 'node:path'

const require = createRequire(import.meta.url)
const {chromium} = require(require.resolve('playwright', {paths: [process.env.HK_BROWSER_TEST_MODULES || process.cwd()]}))
const origin = process.env.HK_WORKFLOW_TEST_ORIGIN || 'http://127.0.0.1:9317'
const definitionId = '1976259152535138301'
const publishedFormId = '1976259152535138303'
const definition = {id: definitionId, businessType: 'LEAVE', definitionCode: 'LEAVE_FLOW', definitionName: '请假审批', extensionService: 'system', status: '0', version: 0}
const schema = JSON.stringify({fields: [{key: 'reason', label: '申请原因', dataType: 'STRING', component: 'input', props: {}}], rules: []})
const layout = JSON.stringify({fill: {columns: 2, items: [{key: 'reason', span: 1}]}, detail: {columns: 2, items: [{key: 'reason', span: 1}]}})
const nodes = [
  {nodeId: 'start', nodeType: 'START', label: '开始', position: {x: 40, y: 42}},
  {nodeId: 'approval', nodeType: 'APPROVAL', label: '主管审批', assigneeRuleCode: 'SPECIFIED_USERS', assigneeRuleParams: {userIds: []}, fieldPermissions: {}, allowedActions: ['APPROVE'], notificationPolicy: {onEnter: true, channels: []}, position: {x: 270, y: 42}},
  {nodeId: 'end', nodeType: 'END', label: '结束', position: {x: 500, y: 42}}
]
const forms = [
  {...definition, id: '1976259152535138302', definitionId, versionNo: 2, versionStatus: 'DRAFT', formSchemaJson: schema, layoutJson: layout, version: 3, createTime: '2026-10-08T08:00:00.000Z'},
  {...definition, id: publishedFormId, definitionId, versionNo: 3, versionStatus: 'PUBLISHED', formSchemaJson: schema, layoutJson: layout, version: 1, createTime: '2026-10-08T08:10:00.000Z'}
]
const processes = [
  {...definition, id: '1976259152535138304', definitionId, formVersionId: forms[0].id, formVersionNo: 2, versionNo: 4, versionStatus: 'DRAFT', version: 1, modelJson: JSON.stringify({businessType: 'LEAVE', nodes, edges: [{source: 'start', target: 'approval'}, {source: 'approval', target: 'end'}]}), createTime: '2026-10-08T08:00:00.000Z'},
  {...definition, id: '1976259152535138305', definitionId, formVersionId: publishedFormId, formVersionNo: 3, versionNo: 3, versionStatus: 'PUBLISHED', version: 2, modelJson: JSON.stringify({businessType: 'LEAVE', nodes: nodes.map(node => ({...node, label: `${node.label} v3`})), edges: []})}
]
const pageResources = ['forms', 'processes'].map((name, index) => ({
  pageId: index + 1, name, routeName: `workflow-${name}`, path: `workflow/${name}`, btns: [],
  columns: [
    {code: 'businessType', name: '业务类型', dataType: 'ENUM', dataSource: 'WorkflowBusinessTypeEnum'},
    {code: 'definitionCode', name: '定义编码', dataType: 'STRING'},
    {code: 'definitionName', name: '定义名称', dataType: 'STRING'},
    {code: 'versionNo', name: '版本', dataType: 'NUMBER'},
    {code: 'versionStatus', name: '版本状态', dataType: 'ARRAY', dataSource: '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"}]'}
  ].map((column, orderNum) => ({...column, columnId: orderNum + 1, orderNum}))
}))
const resource = {systems: [{systemId: 1, code: 'system', name: '系统', systemType: '0', menus: [{menuId: 1, name: '工作流管理', pages: pageResources}]}]}
const browser = await chromium.launch({headless: true, channel: process.env.HK_BROWSER_TEST_CHANNEL || 'msedge'})
const context = await browser.newContext({viewport: {width: 1440, height: 900}})
await context.addInitScript(resource => {
  sessionStorage.setItem('hk-next-profile', JSON.stringify({userId: 1, userName: 'test'}))
  sessionStorage.setItem('hk-next-current-tenant-id', '1')
  sessionStorage.setItem('hk-next-permission-resource', JSON.stringify(resource))
  sessionStorage.setItem('hk-next-permission-resource-owner', '1')
  sessionStorage.setItem('hk-next-permission-resource-expires-at', String(Date.now() + 600000))
  document.cookie = 'hk-next-access-token=local-test; path=/'
}, resource)
const errors = []
const requests = []
const page = await context.newPage()
page.on('pageerror', error => errors.push(error.message))
await page.route('**/hk/api/**', async route => {
  const request = route.request()
  const path = new URL(request.url()).pathname.replace('/hk/api', '')
  requests.push({path, method: request.method(), body: request.postDataJSON()})
  let response = {code: 200, data: []}
  if (path.endsWith('/permission/resource')) response.data = resource
  else if (path.endsWith('/business-definition/list')) response = {code: 200, rows: [definition], total: 1}
  else if (path.endsWith('/form/list')) response = {code: 200, rows: forms, total: forms.length}
  else if (path.endsWith('/process-design/list')) response = {code: 200, rows: processes, total: processes.length}
  else if (path.endsWith('/form/versions')) response.data = forms
  else if (path.endsWith('/form/published-versions')) response.data = forms.filter(form => form.versionStatus === 'PUBLISHED')
  else if (path.endsWith('/process-design/versions')) response.data = processes
  else if (path.endsWith('/form/field-capabilities')) response.data = {STRING: ['input', 'textarea']}
  else if (path.endsWith('/approval-rules')) response.data = [{code: 'SPECIFIED_USERS', name: '指定人员', supportedNodes: ['APPROVAL'], parameterSchema: {}}]
  else if (path.includes('/getEnumByName/') || path.endsWith('/common/enums')) response.data = [{value: 'LEAVE', label: '请假'}]
  else if (path.endsWith('/form/draft')) {
    const body = request.postDataJSON()
    assert.equal(body.definitionCode, definition.definitionCode)
    assert.equal(body.definitionId, definitionId)
    assert.equal(body.id, forms[0].id)
    Object.assign(forms[0], body, {version: forms[0].version + 1})
    response.data = forms[0]
  } else if (path.endsWith('/form/publish')) {
    const body = request.postDataJSON()
    assert.equal(body.definitionCode, definition.definitionCode)
    assert.equal(body.versionNo, 2)
    Object.assign(forms[0], {versionStatus: 'PUBLISHED', version: forms[0].version + 1})
    response.data = forms[0]
  } else if (path.endsWith('/process-design/draft')) {
    const body = request.postDataJSON()
    assert.equal(body.definitionCode, definition.definitionCode)
    assert.equal(body.versionNo, 4)
    assert.equal(body.formVersionId, publishedFormId)
    assert.equal(body.definitionId, definitionId)
    assert.equal(body.id, processes[0].id)
    assert.equal(body.formVersionNo, 3)
    Object.assign(processes[0], body, {version: processes[0].version + 1})
    response.data = processes[0]
  }
  await route.fulfill({json: response})
})
try {
  await page.goto(`${origin}/hk/workflow/processes`)
  await page.waitForLoadState('networkidle')
  assert.equal(await page.locator('tbody tr').count(), 2)
  assert.equal(await page.locator('.system-dynamic-query-bar__field').count(), 3)
  await page.locator('tbody tr').first().getByRole('button', {name: '编辑', exact: true}).click()
  await page.locator('.workflow-process-node').first().waitFor()
  assert.ok(requests.some(request => request.path === '/workflow/form/published-versions'))
  assert.equal(requests.some(request => request.path === '/workflow/form/versions'), false)
  const formVersionField = page.locator('.workflow-filter-field').filter({hasText: '表单版本'})
  await formVersionField.getByRole('button').click()
  await page.getByRole('option').filter({hasText: '表单 v3 · 已发布'}).waitFor()
  assert.equal(await page.getByText('表单 v2 · 草稿', {exact: true}).count(), 0)
  await page.keyboard.press('Escape')
  const canvas = page.locator('.workflow-process-canvas')
  const box = await canvas.boundingBox()
  assert.ok(box.height > 300, `canvas height: ${box.height}`)
  const approval = page.locator('.workflow-process-node').filter({hasText: '主管审批'})
  const nodeBefore = await approval.boundingBox()
  await page.mouse.move(nodeBefore.x + 50, nodeBefore.y + 30)
  await page.mouse.down()
  await page.mouse.move(nodeBefore.x + 90, nodeBefore.y + 100, {steps: 8})
  await page.mouse.up()
  const nodeAfter = await approval.boundingBox()
  assert.ok(nodeAfter.y > nodeBefore.y + 50, 'node must move within canvas')
  await page.getByRole('button', {name: '连线模式', exact: true}).click()
  await page.locator('.workflow-process-node').first().click()
  await approval.click()
  assert.equal(await page.locator('.workflow-process-canvas__edges > path').count(), 2)
  await page.getByRole('button', {name: '自动排版', exact: true}).click()
  await page.getByRole('spinbutton', {name: '画布缩放百分比'}).fill('50')
  await page.getByRole('spinbutton', {name: '画布缩放百分比'}).press('Tab')
  const halfSize = await approval.boundingBox()
  assert.ok(Math.abs(halfSize.width - 100) < 2)
  await page.mouse.move(halfSize.x + 30, halfSize.y + 20)
  await page.mouse.down()
  await page.mouse.move(halfSize.x + 60, halfSize.y + 60, {steps: 5})
  await page.mouse.up()
  const movedHalf = await approval.boundingBox()
  assert.ok(Math.abs(movedHalf.y - halfSize.y - 40) < 3, 'scaled drag follows pointer')
  await page.getByRole('button', {name: '重置缩放', exact: true}).click()
  await page.locator('.workflow-connection-add').first().click()
  await page.getByRole('menuitem', {name: '条件分支', exact: true}).click()
  assert.equal(await page.locator('.workflow-process-node--route').count(), 3)
  assert.equal(await page.locator('.workflow-process-node--join').count(), 1)
  assert.equal(await page.locator('.workflow-connection-menu').count(), 0)
  await page.locator('.workflow-process-node--route').first().click()
  await page.getByText('表单字段', {exact: true}).waitFor()
  await page.locator('.workflow-branch-editor .workflow-field').filter({hasText: '表单字段'}).getByRole('button').click()
  await page.getByRole('option').filter({hasText: '申请原因'}).click()
  const conditionInput = page.locator('.workflow-branch-editor .workflow-field').filter({hasText: '比较值'}).locator('input')
  await conditionInput.fill('请假')
  await page.getByRole('button', {name: '＋添加条件', exact: true}).click()
  assert.equal(await page.locator('.workflow-process-node--route').count(), 4)
  const branchPlus = page.locator('.workflow-connection-add').filter({hasText: '＋'}).last()
  await branchPlus.scrollIntoViewIfNeeded()
  await branchPlus.click()
  await page.getByRole('menuitem', {name: '抄送人', exact: true}).click()
  assert.equal(await page.locator('.workflow-process-node--cc').count(), 1)
  const screenshot = join(tmpdir(), 'hk-workflow-process-canvas-verified.png')
  await page.screenshot({path: screenshot})
  for (const width of [1024, 390]) {
    await page.setViewportSize({width, height: 900})
    await canvas.scrollIntoViewIfNeeded()
    const responsiveCanvas = await canvas.boundingBox()
    assert.ok(responsiveCanvas.height > 250, `canvas remains usable at width ${width}`)
  }
  await page.setViewportSize({width: 1440, height: 900})
  await page.getByRole('button', {name: '保存草稿', exact: true}).click()
  await page.getByText('流程草稿 v4 已保存', {exact: true}).waitFor()
  const savedProcess = JSON.parse(processes[0].modelJson)
  assert.equal(savedProcess.nodes.filter(node => node.gatewayRole === 'ROUTE').length, 4)
  assert.ok(savedProcess.edges.some(edge => edge.condition?.field === 'reason' && edge.condition?.value === '请假'))
  await page.getByRole('button', {name: '确认', exact: true}).click()
  await page.getByRole('button', {name: '返回流程列表'}).click()
  await page.locator('tbody tr').nth(1).getByRole('button', {name: '编辑', exact: true}).click()
  await page.getByText('v3 · 已发布', {exact: true}).waitFor()
  assert.equal(await page.getByRole('button', {name: '保存草稿', exact: true}).isDisabled(), true)
  await page.goto(`${origin}/hk/workflow/forms`)
  await page.waitForLoadState('networkidle')
  await page.locator('tbody tr').first().getByRole('button', {name: '编辑', exact: true}).click()
  await page.getByRole('button', {name: '发布', exact: true}).click()
  await page.getByText('表单 v2 已发布', {exact: true}).waitFor()
  assert.ok(requests.some(request => request.path === '/workflow/form/publish'))
  assert.equal(await page.getByRole('button', {name: '保存草稿', exact: true}).isDisabled(), true)
  assert.deepEqual(errors, [])
  console.log(JSON.stringify({result: 'passed', canvasHeight: box.height, screenshot, apiRequests: requests.length, publishedFormSelected: publishedFormId, exactSnowflakeIds: true}))
} finally {
  await browser.close()
}
