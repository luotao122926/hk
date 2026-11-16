import assert from 'node:assert/strict'
import {test} from 'node:test'
import {getNavigationSystems, isRetiredPage, normalizePageIdentifier} from '../apps/shared/pageNavigationResources.js'

test('旧模块组件标识与新标识保持一致', () => {
    for (const module of ['basic-data', 'mps', 'system', 'job', 'workflow']) {
        assert.equal(normalizePageIdentifier(` /HK-${module.toUpperCase()}/items/index/ `), `${module}/items/index`)
        assert.equal(normalizePageIdentifier(`${module}/items/index`), `${module}/items/index`)
    }
    assert.equal(normalizePageIdentifier('hk-custom/items/index'), 'hk-custom/items/index')
    assert.equal(normalizePageIdentifier('hk-system-sidebar-collapsed'), 'hk-system-sidebar-collapsed')
    assert.equal(normalizePageIdentifier(), '')
})

test('新旧表单设计组件标识均保持退役状态', () => {
    assert.equal(isRetiredPage({component: 'hk-workflow/forms/index'}), true)
    assert.equal(isRetiredPage({component: 'workflow/forms/index'}), true)
    assert.equal(isRetiredPage({component: 'workflow/tasks/index'}), false)
})

test('导航过滤兼容旧缓存并保留普通页面和原始授权快照', () => {
    const pages = [
        {pageId: 1, component: 'hk-workflow/forms/index'},
        {pageId: 2, component: 'workflow/forms/index'},
        {pageId: 3, component: 'hk-workflow/start/index'},
        {pageId: 4, component: 'workflow/start/index'},
        {pageId: 5, component: 'hk-workflow/tasks/index'},
        {pageId: 6, component: 'workflow/outbox/index'},
        {pageId: 7, component: 'hk-basic-data/equipments/index'},
        {pageId: 8, path: '/equipments'},
        {pageId: 9, routeName: 'equipment-information'},
        {pageId: 10, component: 'mps/ibp/equipment-information/index'},
        {pageId: 11, component: 'basic-data/resources/index'},
        {pageId: 12, component: 'mps/ibp/equipment-demand-report/index'},
        {pageId: 13, component: 'hk-basic-data/production-lines/index'},
        {pageId: 14, path: '/production-lines'},
        {pageId: 15, routeName: 'production-line'},
        {pageId: 16, component: 'hk-mps/ibp/production-line/index'},
        {pageId: 17, component: 'basic-data/organizations/index'},
        {pageId: 18, path: '/ibp/production-line'},
        {pageId: 19, routeName: 'ibp-production-line'},
        {pageId: 20, component: 'hk-basic-data/tools/index'},
        {pageId: 21, path: '/tools'},
        {pageId: 22, routeName: 'tooling-information'},
        {pageId: 23, component: 'hk-mps/ibp/tooling-information/index'},
        {pageId: 24, path: '/ibp/tooling-information'},
        {pageId: 25, routeName: 'ibp-tooling-information'}
    ]
    const systems = [{systemId: 1, menus: [{menuId: 1, pages}]}]
    const snapshot = structuredClone(systems)
    assert.deepEqual(getNavigationSystems(systems)[0].menus[0].pages.map(page => page.pageId), [5, 6, 11, 12, 17])
    assert.deepEqual(systems, snapshot)
})
