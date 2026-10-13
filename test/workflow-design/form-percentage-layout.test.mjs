import assert from 'node:assert/strict'
import {readFile} from 'node:fs/promises'
import {createRequire} from 'node:module'

const require = createRequire(import.meta.url)
const typescript = require('../../hk-ui-next/node_modules/typescript')
const source = await readFile(new URL('../../hk-ui-next/apps/workflow/src/utils/workflow-form-layout.ts', import.meta.url), 'utf8')
const compiled = typescript.transpileModule(source, {compilerOptions: {module: typescript.ModuleKind.ESNext}}).outputText
const {normalizeWorkflowFormLayoutSection, buildWorkflowFormRows, parseWorkflowFormLayout} = await import(`data:text/javascript;base64,${Buffer.from(compiled).toString('base64')}`)
const fields = [
  {key: 'a', component: 'input'}, {key: 'b', component: 'number'}, {key: 'c', component: 'textarea'}
]
const legacy = normalizeWorkflowFormLayoutSection({columns: 2, items: [{key: 'a', span: 1}, {key: 'b', span: 1}, {key: 'c', span: 2}]}, fields)
assert.deepEqual(legacy.items.map(item => item.widthPercent), [50, 50, 100])
assert.deepEqual(legacy.items.map(item => item.heightPercent), [100, 100, 220])
assert.deepEqual(buildWorkflowFormRows(fields, legacy.items).map(row => row.map(cell => cell.field.key)), [['a', 'b'], ['c']])
const custom = {columns: 2, items: [
  {key: 'a', span: 1, widthPercent: 37.5, heightPercent: 150},
  {key: 'b', span: 1, widthPercent: 62.5, heightPercent: 200},
  {key: 'c', span: 2, widthPercent: 100, heightPercent: 300}
]}
const restored = parseWorkflowFormLayout(JSON.stringify({fill: custom}), fields).fill
assert.deepEqual(restored, custom)
assert.deepEqual(buildWorkflowFormRows(fields, restored.items).map(row => row.length), [2, 1])
assert.deepEqual(buildWorkflowFormRows([fields[1], fields[0], fields[2]], restored.items).map(row => row.map(cell => cell.item.widthPercent)), [[62.5, 37.5], [100]])
assert.deepEqual(normalizeWorkflowFormLayoutSection(custom, [fields[0], fields[2]]).items.map(item => item.heightPercent), [150, 300])
const constrained = normalizeWorkflowFormLayoutSection({items: [{key: 'a', span: 1, widthPercent: 120, heightPercent: 3000}]}, [fields[0]])
assert.equal(constrained.items[0].widthPercent, 100)
assert.equal(constrained.items[0].heightPercent, 1000)
assert.equal(normalizeWorkflowFormLayoutSection({items: [{key: 'a', span: 1, widthPercent: Infinity}]}, [fields[0]]).items[0].widthPercent, 50)
console.log('PASS: legacy widths, percentage wrapping, save/restore, reorder, remove, invalid dimensions')
