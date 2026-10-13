import assert from 'node:assert/strict'
import {createRequire} from 'node:module'
import {join} from 'node:path'
import {tmpdir} from 'node:os'

const require = createRequire(import.meta.url)
const {chromium} = require(require.resolve('playwright', {paths: [process.env.HK_BROWSER_TEST_MODULES || process.cwd()]}))
const origin = process.env.HK_WORKFLOW_TEST_ORIGIN || 'http://localhost:9307'
const definition = {id: '100', definitionCode: 'LEAVE', definitionName: '请假流程', businessType: 'LEAVE', extensionService: 'system', status: '0'}
const fields = [
  {key: 'name', label: '申请人', dataType: 'STRING', component: 'input', props: {}},
  {key: 'amount', label: '金额', dataType: 'NUMBER', component: 'number', props: {}},
  {key: 'reason', label: '原因', dataType: 'STRING', component: 'textarea', props: {}}
]
let version = {...definition, definitionId: definition.id, id: '201', versionNo: 1, version: 0, versionStatus: 'DRAFT', formSchemaJson: JSON.stringify({fields}), layoutJson: JSON.stringify({fill: {columns: 2, items: fields.map(field => ({key: field.key, span: field.component === 'textarea' ? 2 : 1}))}})}
const resource = {systems: [{systemId: 1, code: 'system', name: '系统', menus: [{menuId: 1, name: '工作流管理', pages: [{
  pageId: 10, name: '表单设计', path: 'workflow/forms', routeName: 'workflow-forms',
  btns: ['查询', '新增', '编辑', '保存草稿', '返回表单列表'].map((name, index) => ({btnId: index + 1, name})),
  columns: [{columnId: 1, code: 'definitionName', name: '定义名称', dataType: 'STRING'}]
}]}]}]}
const errors = []
const browser = await chromium.launch({headless: true, channel: 'msedge'})
try {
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
    const path = new URL(route.request().url()).pathname
    let response = {code: 200, data: []}
    if (path.endsWith('/permission/resource')) {
      response.data = resource
    }
    else if (path.endsWith('/form/list')) {
      response = {code: 200, rows: [version], total: 1}
    }
    else if (path.endsWith('/business-definition/list')) {
      response = {code: 200, rows: [definition], total: 1}
    }
    else if (path.endsWith('/form/versions')) {
      response.data = [version]
    }
    else if (path.endsWith('/form/field-capabilities')) {
      response.data = {STRING: ['input', 'textarea'], NUMBER: ['number'], DATE: ['date'], ARRAY: ['radio', 'select']}
    }
    else if (path.includes('/getEnumByName/')) {
      response.data = [{value: 'LEAVE', label: '请假'}]
    }
    else if (path.endsWith('/form/draft')) {
      version = {...version, ...route.request().postDataJSON(), version: version.version + 1}
      response.data = version
    }
    await route.fulfill({json: response})
  })
  await page.goto(`${origin}/hk/workflow/forms`)
  await page.waitForLoadState('networkidle')
  await page.getByRole('button', {name: '编辑', exact: true}).click()
  const canvas = page.locator('.workflow-form-canvas')
  await canvas.locator('.workflow-form-canvas__field').first().waitFor()
  const cell = key => canvas.locator(`[data-field-key="${key}"]`)
  const setSize = async (key, width, height) => {
    await cell(key).locator('article').click()
    await page.getByRole('spinbutton', {name: '组件宽度百分比'}).fill(String(width))
    await page.getByRole('spinbutton', {name: '组件宽度百分比'}).press('Tab')
    await page.getByRole('spinbutton', {name: '组件高度百分比'}).fill(String(height))
    await page.getByRole('spinbutton', {name: '组件高度百分比'}).press('Tab')
  }
  await setSize('name', 37.5, 100)
  await setSize('amount', 62.5, 200)
  await setSize('reason', 100, 300)
  let a = await cell('name').boundingBox(), b = await cell('amount').boundingBox(), c = await cell('reason').boundingBox()
  assert.ok(Math.abs(a.y - b.y) < 1, JSON.stringify({a, b, c, rows: await canvas.locator('.workflow-form-layout__row').evaluateAll(rows => rows.map(row => [...row.children].map(cell => ({key: cell.dataset.fieldKey, style: cell.getAttribute('style')}))))}))
  assert.ok(Math.abs(a.height - b.height) < 1, 'same row stretches to its tallest component')
  assert.ok(Math.abs(a.width / b.width - 0.6) < 0.02)
  assert.ok(c.y >= b.y + b.height, 'next row starts after the tallest component')
  assert.ok(Math.abs((await cell('amount').locator('input').boundingBox()).height - 84) < 1, JSON.stringify(await cell('amount').locator('input').evaluate(el => ({height: el.getBoundingClientRect().height, minHeight: getComputedStyle(el).minHeight, variable: getComputedStyle(el).getPropertyValue('--workflow-field-height'), style: getComputedStyle(el).height}))))
  await page.getByRole('tab', {name: '填写预览', exact: true}).click()
  const preview = page.locator('.workflow-dynamic-form')
  await preview.locator('[data-field-key="name"]').waitFor()
  const pa = await preview.locator('[data-field-key="name"]').boundingBox()
  const pb = await preview.locator('[data-field-key="amount"]').boundingBox()
  assert.ok(Math.abs(pa.y - pb.y) < 1)
  assert.ok(Math.abs(pa.width / pb.width - 0.6) < 0.02)
  assert.ok(Math.abs((await preview.locator('[data-field-key="amount"] input').boundingBox()).height - 84) < 1)
  await page.getByRole('tab', {name: '设计', exact: true}).click()
  await page.getByRole('button', {name: '保存草稿', exact: true}).click()
  await page.getByText('表单草稿 v1 已保存', {exact: true}).waitFor()
  await page.getByRole('button', {name: '确认', exact: true}).click()
  assert.deepEqual(JSON.parse(version.layoutJson).fill.items.map(item => [item.widthPercent, item.heightPercent]), [[37.5, 100], [62.5, 200], [100, 300]])
  await page.reload()
  await page.waitForLoadState('networkidle')
  await page.getByRole('button', {name: '编辑', exact: true}).click()
  await cell('name').waitFor()
  await cell('amount').locator('article').click()
  assert.equal(await page.getByRole('spinbutton', {name: '组件宽度百分比'}).inputValue(), '62.5')
  assert.equal(await page.getByRole('spinbutton', {name: '组件高度百分比'}).inputValue(), '200')
  await cell('amount').getByTitle('上移', {exact: true}).click()
  assert.equal(await canvas.locator('[data-field-key]').first().getAttribute('data-field-key'), 'amount')
  assert.equal(await page.getByRole('spinbutton', {name: '组件宽度百分比'}).inputValue(), '62.5')
  const drag = await page.evaluateHandle(() => new DataTransfer())
  await drag.evaluate(data => data.setData('application/x-hk-workflow-field-key', 'name'))
  await cell('reason').locator('article').dispatchEvent('drop', {dataTransfer: drag})
  assert.equal(await canvas.locator('[data-field-key]').last().getAttribute('data-field-key'), 'name')
  await cell('name').locator('article').click()
  assert.equal(await page.getByRole('spinbutton', {name: '组件宽度百分比'}).inputValue(), '37.5')
  for (const width of [1024, 390]) {
    await page.setViewportSize({width, height: 900})
    await page.getByRole('tab', {name: '填写预览', exact: true}).click()
    const widths = await preview.evaluate(element => ({client: element.clientWidth, scroll: element.scrollWidth}))
    assert.ok(widths.scroll <= widths.client + 1, `no horizontal overflow at ${width}`)
    await page.getByRole('tab', {name: '设计', exact: true}).click()
  }
  await page.setViewportSize({width: 1440, height: 900})
  const screenshot = join(tmpdir(), 'hk-form-percentage-layout.png')
  await page.screenshot({path: screenshot})
  assert.deepEqual(errors, [])
  console.log(JSON.stringify({result: 'passed', screenshot, checks: 'legacy layout, custom size, row max height, preview, save/reload, reorder, drop, responsive'}))
} finally {
  await browser.close()
}
