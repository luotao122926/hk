const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')
const ts = require('typescript')
const vue = require('vue')

// 仅替换接口和提示框，使用真实的 Vue 响应式、设计器和图模型代码。
function createDesigner(version) {
    const errors = []
    const api = {
        listWorkflowProcessVersions: async () => ({data: [version]}),
        listApprovalRules: async () => ({data: []}),
        showError: message => {
            errors.push(message)
            return Promise.resolve(true)
        }
    }
    const modules = new Map()

    function loadModule(filename) {
        if (modules.has(filename)) {
            return modules.get(filename).exports
        }
        const module = {exports: {}}
        modules.set(filename, module)
        const source = ts.transpileModule(fs.readFileSync(filename, 'utf8'), {
            compilerOptions: {module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022}
        }).outputText
        const localRequire = name => {
            if (name === 'vue') {
                return vue
            }
            if (name === '@hk/core') {
                const enums = loadModule(path.resolve(__dirname, '../packages/core/src/common-enums.ts'))
                return Object.assign(api, enums)
            }
            if (name === './useWorkflowEnumOptions') {
                return {useWorkflowEnumOptions: () => ({getLabel: value => value})}
            }
            return loadModule(path.resolve(path.dirname(filename), `${name}.ts`))
        }
        new Function('require', 'module', 'exports', source)(localRequire, module, module.exports)
        return module.exports
    }

    const filename = path.resolve(__dirname, '../apps/workflow/src/composables/useWorkflowProcessDesigner.ts')
    return {designer: loadModule(filename).useWorkflowProcessDesigner(), api, errors}
}

const business = {id: '100', definitionCode: 'PURCHASE', definitionName: '采购', businessType: 'PURCHASE'}

function processVersion(model, status = 'DRAFT') {
    return {
        id: '200', definitionId: business.id, versionNo: 1, version: 0,
        versionStatus: status, modelJson: JSON.stringify(model)
    }
}

function processModel(extra = {}) {
    return {
        businessType: 'PURCHASE',
        nodes: [{nodeId: 'start', nodeType: 'START'}, {nodeId: 'end', nodeType: 'END'}],
        edges: [{source: 'start', target: 'end'}],
        ...extra
    }
}

test('没有可选业务字段的流程版本可以进入画布', async () => {
    const {designer, errors} = createDesigner(processVersion(processModel()))
    await designer.loadWorkspace(business, false, 1)
    assert.equal(designer.loading.value, false)
    assert.deepEqual(designer.formFields.value, [])
    assert.equal(designer.model.value.nodes.length, 2)
    assert.deepEqual(errors, [])
})

test('空字段快照和未填写选项的字段不会阻断画布渲染', async () => {
    const {designer} = createDesigner(processVersion(processModel({fields: null})))
    await designer.loadWorkspace(business, false, 1)
    assert.deepEqual(designer.formFields.value, [])
    designer.model.value.fields = [
        {key: 'amount', label: '金额', dataType: 'NUMBER', conditionEnabled: true},
        {key: 'buyer', label: '采购人', dataType: 'OBJECT', children: null}
    ]
    assert.equal(designer.formFields.value[0].component, 'number')
    assert.equal(designer.formFields.value.length, 1)
})

test('请求失败后立即结束加载，不等待用户关闭错误弹框', async () => {
    const {designer, api} = createDesigner(processVersion(processModel()))
    api.listWorkflowProcessVersions = async () => {
        throw new Error('版本查询失败')
    }
    let closePrompt
    api.showError = () => new Promise(resolve => {
        closePrompt = resolve
    })
    const loading = designer.loadWorkspace(business, false, 1)
    await new Promise(resolve => setImmediate(resolve))
    try {
        assert.equal(designer.loading.value, false)
        assert.equal(designer.loadFailed.value, true)
    } finally {
        closePrompt(true)
        await loading
    }
})

test('非法模型触发错误提示，不将无效版本写入当前设计状态', async () => {
    const {designer, errors} = createDesigner(processVersion({nodes: null, edges: []}))
    await designer.loadWorkspace(business, false, 1)
    assert.equal(designer.loading.value, false)
    assert.equal(designer.loadFailed.value, true)
    assert.equal(designer.draftId.value, undefined)
    assert.equal(designer.model.value.nodes.length, 3)
    assert.equal(errors.length, 1)
})

test('失败之后重试能够恢复正确的版本、坐标和已发布编辑状态', async () => {
    const model = processModel({
        fields: [], nodes: [
            {nodeId: 'start', nodeType: 'START', position: {x: 12, y: 34}},
            {nodeId: 'end', nodeType: 'END', position: {x: 56, y: 78}}
        ]
    })
    const version = processVersion(model, 'PUBLISHED')
    const {designer, api} = createDesigner(version)
    api.listWorkflowProcessVersions = async () => {
        throw new Error('加载失败')
    }
    await designer.loadWorkspace(business, false, 1)
    api.listWorkflowProcessVersions = async () => ({data: [version]})
    await designer.loadWorkspace(business, false, 1)
    assert.equal(designer.loadFailed.value, false)
    assert.equal(designer.readOnly.value, false)
    assert.equal(designer.isPublished.value, true)
    assert.deepEqual(designer.model.value.nodes[0].position, {x: 12, y: 34})
    assert.deepEqual(designer.model.value.edges, model.edges)
})

test('已发布画布可以调整并以原版本信息保存为新草稿，然后发布新版本', async () => {
    const published = processVersion(processModel(), 'PUBLISHED')
    const {designer, api, errors} = createDesigner(published)
    await designer.loadWorkspace(business, false, 1)
    designer.model.value.nodes[0].label = '修改后标题'
    const draft = {...published, id: '201', versionNo: 2, versionStatus: 'DRAFT'}
    let payload
    let publishPayload
    api.saveWorkflowProcessDraft = async request => {
        payload = request
        draft.modelJson = request.modelJson
        api.listWorkflowProcessVersions = async () => ({data: [draft, published]})
        return {data: draft}
    }
    api.publishWorkflowDesign = async request => {
        publishPayload = request
        draft.versionStatus = 'PUBLISHED'
        published.versionStatus = 'SUPERSEDED'
    }
    api.showNotice = async () => true
    await designer.publish()
    assert.equal(payload.id, published.id)
    assert.equal(payload.versionNo, 1)
    assert.equal(payload.version, 0)
    assert.equal(JSON.parse(payload.modelJson).nodes[0].label, '修改后标题')
    assert.equal(publishPayload.processVersionId, draft.id)
    assert.equal(publishPayload.versionNo, 2)
    assert.equal(designer.isPublished.value, true)
    assert.deepEqual(errors, [])
})

test('已替代的历史画布保留只读状态', async () => {
    const {designer} = createDesigner(processVersion(processModel(), 'SUPERSEDED'))
    await designer.loadWorkspace(business, false, 1)
    assert.equal(designer.readOnly.value, true)
    assert.equal(await designer.save(false), undefined)
})
