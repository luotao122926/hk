import assert from 'node:assert/strict'
import {test} from 'node:test'
import {getNavigationSystems, isRetiredPage} from '../apps/shared/pageNavigationResources.js'

test('模具工装新页面沿用 tools 路径时仍进入导航，旧工具页面继续过滤', () => {
    const current = {pageId: 101, path: 'tools', routeName: 'Tools', component: 'mps/tools/index'}
    const legacy = {pageId: 102, path: 'tools', component: 'basic-data/tools/index'}
    assert.equal(isRetiredPage(current), false)
    assert.equal(isRetiredPage(legacy), true)
    const systems = [{systemId: 1, menus: [{menuId: 2, pages: [legacy, current], children: []}]}]
    const result = getNavigationSystems(systems)
    assert.deepEqual(result[0].menus[0].pages.map(page => page.pageId), [101])
    assert.equal(systems[0].menus[0].pages.length, 2)
})
