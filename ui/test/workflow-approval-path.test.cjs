const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')
const ts = require('typescript')

function load(filename) {
    const module = {exports: {}}
    const compiled = ts.transpileModule(fs.readFileSync(filename, 'utf8'), {
        compilerOptions: {module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022}
    }).outputText
    new Function('require', 'module', 'exports', compiled)(name =>
        load(path.resolve(path.dirname(filename), `${name}.ts`)), module, module.exports)
    return module.exports
}

const {approvalPathProgress} = load(
    path.resolve(__dirname, '../apps/workflow/src/utils/workflow-approval-path.ts'))

test('审批路径只转换审批节点状态和办理人名称', () => {
    const pathData = {
        nodes: [
            {nodeId: 'approval', label: '采购审批', approvalType: '审批', state: 'CURRENT', participants: ['luogu']},
            {nodeId: 'countersign', label: '财务会签', approvalType: '会签', state: 'WAITING', participants: []}
        ]
    }
    const progress = approvalPathProgress(pathData)
    assert.deepEqual(progress.approval, {state: 'CURRENT', label: '审批中', participants: 'luogu'})
    assert.deepEqual(progress.countersign, {state: 'WAITING', label: '待审批', participants: ''})
})

test('空审批路径不会导致详情展示崩溃', () => {
    assert.deepEqual(approvalPathProgress(), {})
    assert.deepEqual(approvalPathProgress({nodes: []}), {})
})
