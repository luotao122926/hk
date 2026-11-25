const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')
const ts = require('typescript')

function createClient() {
    const calls = []
    const cache = new Map()
    const stubs = {
        'config/runtime': {runtimeEnv: {gatewayOrigin: '', prefixes: {workflow: '/workflow'}}, resolveCurrentServicePrefix: () => '/basic-data'},
        './storage': {getAccessToken: () => '', getCurrentTenantId: () => '', getPermissionContext: () => ({}), clearAuthSession() {}},
        'core/prompt': {showError() {}},
        './auth-guards': {createCurrentLoginRedirect() {}},
        './list-sort': {resolveListRequestSort: () => ({column: 'createTime', direction: 'desc'})}
    }
    function load(name) {
        const filename = path.resolve(__dirname, '../packages/core/src', `${name}.ts`)
        if (cache.has(filename)) {
            return cache.get(filename)
        }
        const module = {exports: {}}
        const source = fs.readFileSync(filename, 'utf8').replaceAll('import.meta.env', '({})')
        const compiled = ts.transpileModule(source, {
            compilerOptions: {module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022}
        }).outputText
        const fetch = async (url, options) => {
            calls.push({url, ...options})
            return new Response(JSON.stringify({code: 200, data: []}), {headers: {'content-type': 'application/json'}})
        }
        new Function('require', 'module', 'exports', 'fetch', compiled)(
            name => stubs[name] || load(name), module, module.exports, fetch)
        cache.set(filename, module.exports)
        return module.exports
    }
    return {calls, load}
}

test('标准工序资源池通过 JSON 保留标准工序、资源池及主备优先级，编辑使用 PUT', async () => {
    const {calls, load} = createClient()
    const api = load('standard-routing-resource-pool-api')
    assert.equal(calls.length, 0)
    const row = {...api.createEmptyStandardRoutingResourcePool(), standardRoutingId: '987654321098765432', poolCode: 'P01', priorityFlag: 'BACK'}
    await api.saveStandardRoutingResourcePool(row)
    assert.equal(calls[0].url, '/basic-data/standardRoutingResourcePool/add')
    assert.equal(calls[0].method, 'POST')
    assert.deepEqual(JSON.parse(calls[0].body), row)
    await api.listStandardRoutingResourcePools({standardRoutingId: row.standardRoutingId, poolCode: 'P01', priorityFlag: 'BACK', ids: [77], pageNum: 2})
    const url = new URL(calls[1].url, 'http://localhost')
    assert.equal(url.pathname, '/basic-data/standardRoutingResourcePool/list')
    assert.equal(url.searchParams.get('pageNum'), '2')
    assert.equal(calls[1].method, 'POST')
    assert.deepEqual(JSON.parse(calls[1].body), {standardRoutingId: row.standardRoutingId, poolCode: 'P01', priorityFlag: 'BACK', ids: [77]})
    await api.saveStandardRoutingResourcePool({...row, id: 77})
    assert.equal(calls[2].method, 'PUT')
    assert.equal(calls[2].url, '/basic-data/standardRoutingResourcePool/edit')
})

test('标准工艺路径步骤保留分组编号、顺序号及标准工序主键，并通过 JSON 查询', async () => {
    const {calls, load} = createClient()
    const api = load('standard-routing-step-api')
    assert.equal(calls.length, 0)
    const row = {...api.createEmptyStandardRoutingStep(), standardRoutingStepCode: 'P01', seqNo: 2, standardRoutingId: '987654321098765432'}
    await api.saveStandardRoutingStep(row)
    assert.equal(calls[0].url, '/basic-data/standardRoutingStep/add')
    assert.equal(calls[0].method, 'POST')
    assert.deepEqual(JSON.parse(calls[0].body), row)
    await api.listStandardRoutingSteps({standardRoutingStepCode: 'P01', seqNo: 2, standardRoutingId: row.standardRoutingId, ids: [77], pageNum: 3})
    const url = new URL(calls[1].url, 'http://localhost')
    assert.equal(url.pathname, '/basic-data/standardRoutingStep/list')
    assert.equal(url.searchParams.get('pageNum'), '3')
    assert.deepEqual(JSON.parse(calls[1].body), {standardRoutingStepCode: 'P01', seqNo: 2, standardRoutingId: row.standardRoutingId, ids: [77]})
    await api.saveStandardRoutingStep({...row, id: 77})
    assert.equal(calls[2].method, 'PUT')
    assert.equal(calls[2].url, '/basic-data/standardRoutingStep/edit')
})

test('标准工序列表使用 JSON 查询，新增编辑使用对应接口且保留业务字段', async () => {
    const {calls, load} = createClient()
    const api = load('standard-routing-api')
    await api.listStandardRoutings({standardRoutingCode: 'R01', standardRoutingName: '切割', ids: [77], pageNum: 2, pageSize: 20})
    const url = new URL(calls[0].url, 'http://localhost')
    assert.equal(url.pathname, '/basic-data/standardRouting/list')
    assert.equal(url.searchParams.get('pageNum'), '2')
    assert.equal(calls[0].method, 'POST')
    assert.deepEqual(JSON.parse(calls[0].body), {standardRoutingCode: 'R01', standardRoutingName: '切割', ids: [77]})
    const row = {...api.createEmptyStandardRouting(), standardRoutingCode: 'R01', standardRoutingName: '切割'}
    await api.saveStandardRouting(row)
    assert.equal(calls[1].url, '/basic-data/standardRouting/add')
    assert.equal(calls[1].method, 'POST')
    assert.deepEqual(JSON.parse(calls[1].body), row)
    await api.saveStandardRouting({...row, id: 77})
    assert.equal(calls[2].url, '/basic-data/standardRouting/edit')
    assert.equal(calls[2].method, 'PUT')
    assert.equal(JSON.parse(calls[2].body).id, 77)
})

test('JSON 查询保留类型和嵌套结构，分页排序独立传输且不修改入参', async () => {
    const {calls, load} = createClient()
    const query = {pageNum: 3, pageSize: 20, status: '0', count: 0, enabled: false,
        codes: ['A', 'B'], params: {key: 'value'}, empty: '', ignored: null}
    await load('request').queryRequest('/basic-data/item/list', query)
    const call = calls[0]
    const url = new URL(call.url, 'http://localhost')
    assert.equal(call.method, 'POST')
    assert.equal(call.headers.get('Content-Type'), 'application/json')
    assert.equal(url.searchParams.get('pageNum'), '3')
    assert.equal(url.searchParams.get('pageSize'), '20')
    assert.equal(url.searchParams.get('orderByColumn'), 'createTime')
    assert.equal(url.searchParams.get('isAsc'), 'desc')
    assert.equal(url.searchParams.has('status'), false)
    assert.deepEqual(JSON.parse(call.body), {status: '0', count: 0, enabled: false, codes: ['A', 'B'], params: {key: 'value'}})
    assert.equal(query.pageNum, 3)
    assert.equal(query.empty, '')
})

test('默认分页、显式排序、空树筛选和本地日期时间正确传递', async () => {
    const {calls, load} = createClient()
    await load('request').queryRequest('/system/loginInfo/list', {
        orderByColumn: 'accessTime', isAsc: 'asc', createTimeStart: '2026-11-02T08:30', accessTime: '2026-11-02T08:30:10'
    })
    const url = new URL(calls[0].url, 'http://localhost')
    assert.equal(url.searchParams.get('pageNum'), '1')
    assert.equal(url.searchParams.get('pageSize'), '10')
    assert.equal(url.searchParams.get('orderByColumn'), 'accessTime')
    assert.deepEqual(JSON.parse(calls[0].body), {createTimeStart: '2026-11-02 08:30:00', accessTime: '2026-11-02 08:30:10'})
    await load('system-user-api').listDeptTree()
    assert.equal(calls[1].url, '/system/user/deptTree')
    assert.equal(calls[1].body, '{}')
    assert.equal(calls[1].method, 'POST')
})

test('动态 DTO 下拉使用 POST，字典标量下拉继续 GET，缓存按筛选条件隔离', async () => {
    const {calls, load} = createClient()
    const options = load('common-option-api')
    await options.getCommonApiOptions('/system/user/options?status=0', 2, {userName: '张三'})
    await options.getCommonApiOptions('/system/user/options?status=0', 2, {userName: '张三'})
    await options.getCommonApiOptions('/system/user/options?status=0', 2, {userName: '李四'})
    await options.getCommonApiOptions('/system/dict/data/options/item_uom')
    assert.equal(calls.length, 3)
    assert.equal(calls[0].url, '/system/user/options?pageNum=2')
    assert.equal(calls[0].method, 'POST')
    assert.deepEqual(JSON.parse(calls[0].body), {status: '0', userName: '张三'})
    assert.deepEqual(JSON.parse(calls[1].body), {status: '0', userName: '李四'})
    assert.equal(calls[2].method, 'GET')
    assert.equal(calls[2].body, undefined)
})

test('job 偏移分页和保存 JSON 契约同步', async () => {
    const {calls, load} = createClient()
    const api = load('job-api')
    await api.listJobGroups({pageNum: 3, pageSize: 20, appname: 'system'})
    assert.deepEqual(JSON.parse(calls[0].body), {appname: 'system', offset: 40, pagesize: 20})
    await api.saveJobGroup({id: 1, appname: 'system', name: '系统执行器', addressType: 0})
    assert.equal(calls[1].method, 'POST')
    assert.equal(calls[1].headers.get('Content-Type'), 'application/json')
    assert.equal(JSON.parse(calls[1].body).id, 1)
})

test('基础数据八类下拉按需请求单页，加载模块时不预取选项', async () => {
    const {calls, load} = createClient()
    const resources = [
        ['customer', 'listCustomerLabelValueOptions', 'customer'],
        ['plan-location', 'listPlanLocationLabelValueOptions', 'planLocation'],
        ['pool-capacity-bucket', 'listPoolCapacityBucketLabelValueOptions', 'poolCapacityBucket'],
        ['item-family', 'listItemFamilyLabelValueOptions', 'itemFamily'],
        ['resource-pool', 'listResourcePoolLabelValueOptions', 'resourcePool'],
        ['resource', 'listResourceLabelValueOptions', 'resource'],
        ['sales-order', 'listSalesOrderLabelValueOptions', 'salesOrder'],
        ['warehouse', 'listWarehouseLabelValueOptions', 'warehouse']
    ]
    const apis = resources.map(([module]) => load(`${module}-api`))
    assert.equal(calls.length, 0)
    for (const [index, [, method, resource]] of resources.entries()) {
        await apis[index][method]()
        const first = calls.at(-1)
        assert.equal(first.url, `/basic-data/${resource}/labelValueOptions?pageNum=1`)
        assert.equal(first.method, 'GET')
        assert.equal(first.body, undefined)
        await apis[index][method](2)
        assert.equal(calls.at(-1).url, `/basic-data/${resource}/labelValueOptions?pageNum=2`)
        await apis[index][method](2)
        assert.equal(calls.length, (index + 1) * 2)
    }
})

test('仓库物料映射通过 POST JSON 传递筛选条件，空条件不附带分页', async () => {
    const {calls, load} = createClient()
    const api = load('item-warehouse-api')
    await api.getWarehouseItemMap()
    await api.getWarehouseItemMap({warehouseCode: 'WH-01', orgCode: 'ORG-01', status: '0'})
    for (const call of calls) {
        assert.equal(call.url, '/basic-data/itemWarehouse/warehouseItemMap')
        assert.equal(call.method, 'POST')
        assert.equal(call.headers.get('Content-Type'), 'application/json')
    }
    assert.equal(calls[0].body, '{}')
    assert.deepEqual(JSON.parse(calls[1].body), {warehouseCode: 'WH-01', orgCode: 'ORG-01', status: '0'})
})

test('物料组及规格使用新接口和字段，关联保存仍提交真实标识', async () => {
    const {calls, load} = createClient()
    await load('item-family-api').listItemFamilies({pageNum: 1, pageSize: 10, itemFamilyCode: 'F01'})
    assert.equal(calls[0].url.split('?')[0], '/basic-data/itemFamily/list')
    assert.deepEqual(JSON.parse(calls[0].body), {itemFamilyCode: 'F01'})
    await load('item-group-specification-api').createItemGroupSpecification({
        itemGroupId: 123, itemGroupCode: 'F01', itemGroupName: '物料组', specification: '尺寸', specificationData: '10mm'
    })
    assert.equal(calls[1].url, '/basic-data/itemGroupSpecification/add')
    assert.equal(JSON.parse(calls[1].body).itemGroupId, 123)
    await load('item-api').createItem({itemCode: 'I01', itemFamilyId: '123', itemFamilyName: '物料组'})
    assert.equal(JSON.parse(calls[2].body).itemFamilyId, '123')
})
