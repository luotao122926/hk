import assert from 'node:assert/strict'
import {readFileSync} from 'node:fs'
import {createRequire} from 'node:module'
import {test} from 'node:test'
const require = createRequire(new URL('../../hk-ui-next/package.json', import.meta.url))
const ts = require('typescript')
const source = readFileSync(new URL('../../hk-ui-next/apps/workflow/src/utils/workflow-process-graph.ts', import.meta.url), 'utf8')
const code = ts.transpileModule(source, {compilerOptions: {target: ts.ScriptTarget.ES2022, module: ts.ModuleKind.ES2022}}).outputText
const {insertProcessNode, appendBranch, layoutProcess, removeProcessNode, nodeHeight} = await import(`data:text/javascript;base64,${Buffer.from(code).toString('base64')}`)
function initial() {
  return {businessType: 'LEAVE', nodes: [{nodeId: 'start', nodeType: 'START', label: '申请人'}, {nodeId: 'end', nodeType: 'END', label: '结束'}], edges: [{source: 'start', target: 'end'}]}
}
function assertConnected(model) {
  const ids = new Set(model.nodes.map(node => node.nodeId))
  const visited = new Set(), pending = ['start']
  while (pending.length) { const id = pending.pop(); if (visited.has(id)) continue; visited.add(id); pending.push(...model.edges.filter(edge => edge.source === id).map(edge => edge.target)) }
  assert.deepEqual(visited, ids)
  for (const edge of model.edges) { assert.ok(ids.has(edge.source)); assert.ok(ids.has(edge.target)) }
}
test('普通插入保留上下游连接', () => {
  const model = initial(), id = insertProcessNode(model, 0, 'APPROVAL')
  assert.deepEqual(model.edges.map(edge => [edge.source, edge.target]), [['start', id], [id, 'end']])
  assertConnected(model)
})
test('条件分支生成两条条件及默认路径，并汇合到原有下游', () => {
  const model = initial(), id = insertProcessNode(model, 0, 'CONDITION')
  const split = model.nodes.find(node => node.nodeId === id)
  const branches = model.edges.filter(edge => edge.source === id)
  assert.equal(branches.length, 3)
  assert.equal(branches.filter(edge => edge.defaultFlow).length, 1)
  assert.equal(model.edges.find(edge => edge.source === split.joinNodeId).target, 'end')
  const cards = model.nodes.filter(node => node.gatewayRole === 'ROUTE')
  assert.equal(new Set(cards.map(node => node.position.x)).size, 3)
  assertConnected(model)
})
test('插入保留默认条件与稳定分支标识，新增条件排在默认路径之前', () => {
  const model = initial(), split = insertProcessNode(model, 0, 'CONDITION')
  const defaultIndex = model.edges.findIndex(edge => edge.defaultFlow)
  const branchId = model.edges[defaultIndex].id
  insertProcessNode(model, defaultIndex, 'CC')
  assert.equal(model.edges.find(edge => edge.id === branchId).defaultFlow, true)
  appendBranch(model, split)
  layoutProcess(model)
  assert.equal(model.edges.filter(edge => edge.source === split).at(-1).defaultFlow, true)
  assertConnected(model)
})
test('嵌套分支及不等长路径不覆盖汇合后的节点', () => {
  const model = initial(), outer = insertProcessNode(model, 0, 'CONDITION')
  const route = model.nodes.find(node => node.branchOwnerId === outer)
  const nested = insertProcessNode(model, model.edges.findIndex(edge => edge.source === route.nodeId), 'PARALLEL')
  const nestedRoute = model.nodes.find(node => node.branchOwnerId === nested)
  insertProcessNode(model, model.edges.findIndex(edge => edge.source === nestedRoute.nodeId), 'APPROVAL')
  const join = model.nodes.find(node => node.nodeId === model.nodes.find(node => node.nodeId === outer).joinNodeId)
  const innerJoin = model.nodes.find(node => node.nodeId === model.nodes.find(node => node.nodeId === nested).joinNodeId)
  assert.ok(join.position.y > innerJoin.position.y + nodeHeight(innerJoin))
  for (const node of model.nodes) assert.ok(Number.isFinite(node.position.x) && Number.isFinite(node.position.y))
  assertConnected(model)
})
test('删除整个分支恢复原连接，不留下内部节点', () => {
  const model = initial(), split = insertProcessNode(model, 0, 'CONDITION')
  assert.equal(removeProcessNode(model, split), true)
  assert.equal(model.nodes.length, 2)
  assert.deepEqual(model.edges.map(edge => [edge.source, edge.target]), [['start', 'end']])
})
test('删除单一路径及内部节点，至少保留两条路径', () => {
  const model = initial(), split = insertProcessNode(model, 0, 'CONDITION')
  const route = model.nodes.find(node => node.branchOwnerId === split)
  insertProcessNode(model, model.edges.findIndex(edge => edge.source === route.nodeId), 'APPROVAL')
  removeProcessNode(model, route.nodeId)
  assertConnected(model)
  assert.equal(model.edges.filter(edge => edge.source === split).length, 2)
  assert.throws(() => removeProcessNode(model, model.nodes.find(node => node.branchOwnerId === split).nodeId), /至少保留两条/)
})
test('删除分支出口插入的普通节点保留分支编辑标识', () => {
  const model = initial(), split = insertProcessNode(model, 0, 'CONDITION')
  const index = model.edges.findIndex(edge => edge.source === split)
  const id = model.edges[index].id
  const inserted = insertProcessNode(model, index, 'APPROVAL')
  removeProcessNode(model, inserted)
  assert.ok(model.edges.some(edge => edge.id === id))
  assertConnected(model)
})
