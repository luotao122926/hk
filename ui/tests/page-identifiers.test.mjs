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
        {pageId: 6, component: 'workflow/outbox/index'}
    ]
    const systems = [{systemId: 1, menus: [{menuId: 1, pages}]}]
    const snapshot = structuredClone(systems)
    assert.deepEqual(getNavigationSystems(systems)[0].menus[0].pages.map(page => page.pageId), [5, 6])
    assert.deepEqual(systems, snapshot)
})
