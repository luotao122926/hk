import assert from 'node:assert/strict'
import {createRequire} from 'node:module'

const require = createRequire(import.meta.url)
const {chromium} = require(require.resolve('playwright', {paths: [process.env.HK_BROWSER_TEST_MODULES || process.cwd()]}))
const origin = process.env.HK_WORKFLOW_TEST_ORIGIN || 'http://localhost:9307'
const resource = {systems: [{systemId: 1, code: 'system', name: '系统', menus: [{menuId: 1, name: '工作流管理', pages: [
  {pageId: 10, name: '流程设计', path: 'workflow/processes', routeName: 'workflow-processes',
    btns: [{btnId: 1, name: '编辑'}], columns: [
      {columnId: 1, code: 'definitionName', name: '定义名称', dataType: 'STRING'}
    ]}
]}]}]}
const model = {businessType: 'LEAVE', nodes: [
  {nodeId: 'start', nodeType: 'START', label: '发起申请', position: {x: 240, y: 40}},
  {nodeId: 'approval1', nodeType: 'APPROVAL', label: '审批', position: {x: 240, y: 220},
    assigneeRuleCode: 'SPECIFIED_USERS', assigneeRuleParams: {userIds: []}},
  {nodeId: 'end', nodeType: 'END', label: '流程结束', position: {x: 240, y: 400}}
], edges: [{source: 'start', target: 'approval1'}, {source: 'approval1', target: 'end'}]}
let versionStatus = 'DRAFT'
const version = () => ({id: '20', definitionId: '10', definitionCode: 'LEAVE', definitionName: '测试流程',
  businessType: 'LEAVE', versionNo: 1, versionStatus, formVersionId: '30', formVersionNo: 1,
  modelJson: JSON.stringify(model)})
const errors = []
const browser = await chromium.launch({headless: true, channel: 'msedge'})
const context = await browser.newContext({viewport: {width: 1600, height: 1000}})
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
  const path = new URL(route.request().url()).pathname.replace('/hk/api', '')
  let result = {code: 200, data: []}
  if (path.endsWith('/permission/resource')) result.data = resource
  else if (path.endsWith('/process-design/list')) result = {code: 200, total: 1, rows: [version()]}
  else if (path.endsWith('/process-design/versions')) result.data = [version()]
  else if (path.endsWith('/form/published-versions')) result.data = [{id: '30', versionNo: 1, formSchemaJson: '{"fields":[]}'}]
  else if (path.endsWith('/process-design/approval-rules')) result.data = [{code: 'SPECIFIED_USERS', name: '指定人员',
    supportedNodes: ['APPROVAL', 'COUNTERSIGN', 'CC'], parameterSchema: {userIds: 'string[]'}}]
  await route.fulfill({json: result})
})

async function openDesigner() {
  await page.goto(`${origin}/hk/workflow/processes`)
  await page.waitForLoadState('networkidle')
  await page.getByRole('button', {name: '编辑', exact: true}).click()
  await page.locator('.workflow-process-node').first().waitFor()
  await page.waitForLoadState('networkidle')
}

try {
  await openDesigner()
  assert.equal(await page.locator('.workflow-process-node:visible').count(), 3)
  assert.equal(await page.locator('.workflow-node-palette__item:visible').count(), 5)
  assert.equal(await page.locator('.workflow-connection-add:visible').count(), 2)
  assert.equal(await page.getByRole('button', {name: '保存草稿', exact: true}).isVisible(), false)
  assert.equal(await page.getByRole('button', {name: '发布', exact: true}).isVisible(), false)
  await page.getByRole('button', {name: '放大画布', exact: true}).click()
  assert.equal(await page.getByRole('spinbutton', {name: '画布缩放百分比'}).inputValue(), '110')
  await page.getByRole('button', {name: '重置缩放', exact: true}).click()
  const node = page.locator('.workflow-process-node--approval').first()
  await node.click()
  const before = await node.boundingBox()
  await page.mouse.move(before.x + 60, before.y + 40)
  await page.mouse.down()
  await page.mouse.move(before.x + 110, before.y + 70, {steps: 8})
  await page.mouse.up()
  const after = await node.boundingBox()
  assert.ok(after.x > before.x + 40 && after.y > before.y + 20)
  await page.locator('.workflow-connection-add').first().click()
  await page.getByRole('menuitem', {name: '条件分支'}).click()
  assert.equal(await page.locator('.workflow-process-node--split:visible').count(), 1)
  assert.equal(await page.locator('.workflow-process-node--route:visible').count(), 3)
  await page.getByRole('button', {name: '返回流程列表', exact: true}).click()
  versionStatus = 'PUBLISHED'
  await openDesigner()
  assert.equal(await page.locator('.workflow-process-node:visible').count(), 3)
  assert.equal(await page.locator('.workflow-node-palette__item:visible').count(), 5)
  assert.equal(await page.locator('.workflow-connection-add').count(), 0)
  assert.ok(await page.locator('.workflow-node-palette').evaluate(el => Boolean(el.closest('[inert]'))))
  await page.getByRole('button', {name: '缩小画布', exact: true}).click()
  assert.equal(await page.getByRole('spinbutton', {name: '画布缩放百分比'}).inputValue(), '90')
  assert.deepEqual(errors, [])
  console.log(JSON.stringify({result: 'passed', nodesVisible: true, paletteVisible: true, zoom: true,
    dragging: true, branchInsertion: true, businessPermissionsPreserved: true, publishedReadOnly: true}))
} catch (cause) {
  console.error(JSON.stringify({errors, text: await page.locator('body').innerText()}))
  throw cause
} finally {
  await browser.close()
}
