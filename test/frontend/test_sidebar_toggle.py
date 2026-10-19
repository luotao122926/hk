"""侧边栏真实组件的层级收放、动画中断及重复操作性能验证。"""
import json
import unittest

from playwright.sync_api import expect, sync_playwright


class SidebarToggleTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.playwright = sync_playwright().start()
        cls.browser = cls.playwright.chromium.launch(headless=True, channel='msedge')

    @classmethod
    def tearDownClass(cls):
        cls.browser.close()
        cls.playwright.stop()

    def setUp(self):
        self.context = self.browser.new_context(viewport={'width': 1440, 'height': 1000})
        self.page = self.context.new_page()
        self.errors = []
        self.page.on('pageerror', lambda error: self.errors.append(str(error)))
        self.page.route('**/sidebar-toggle-test', lambda route: route.fulfill(
            content_type='text/html', body='<html><body><div id="fixture"></div></body></html>'))
        self.page.route('**/hk/api/**', lambda route: route.fulfill(
            json={'code': 200, 'data': [], 'rows': [], 'total': 0}))
        self.page.goto('http://localhost:9305/hk/system/sidebar-toggle-test')
        self.page.evaluate(r"""async () => {
            const base = '/hk/system/';
            const source = await (await fetch(base + 'src/components/SystemDialog.vue')).text();
            const vuePath = source.match(/from "([^"]*\/vue\.js[^\"]*)"/)[1];
            window.Vue = await import(vuePath);
            window.workspace = base + '@fs/C:/project/hk/hk-ui/';
            await import(window.workspace + 'packages/ui/src/theme.css');
        }""")

    def tearDown(self):
        self.context.close()

    def test_tree_index_is_cached_during_toggles(self):
        result = self.page.evaluate("""async () => {
            const {shallowRef, ref, nextTick} = window.Vue;
            const {usePermissionSidebarTree} = await import(window.workspace + 'packages/ui/src/permission-sidebar.ts');
            let pageReads = 0;
            const menus = Array.from({length: 20}, (_, i) => ({menuId: i + 1, name: `菜单${i}`,
                children: Array.from({length: 4}, (_, j) => ({menuId: 100 + i*4+j, name: `子菜单${i}-${j}`,
                    pages: Array.from({length: 6}, (_, k) => ({pageId: 10000+i*100+j*10+k, name: `页面${k}`,
                        get children() {pageReads++; return []}}))})),
                pages: [{pageId: 20000+i, name: `直属页面${i}`, get children() {pageReads++; return []}}]
            }));
            const source = shallowRef(menus);
            const tree = usePermissionSidebarTree({menus: source, collapsed: ref(false)});
            tree.visibleMenus.value;
            const initialReads = pageReads;
            const started = performance.now();
            for (let i = 0; i < 40; i++) {
                tree.toggleMenu(menus[0]);
                tree.visibleMenus.value;
                await nextTick();
            }
            const repeatedReads = pageReads - initialReads;
            const elapsedMs = performance.now() - started;
            source.value = [{menuId: 'replacement', name: '新系统', pages: [{pageId: 'new', name: '新页面'}]}];
            const refreshed = tree.visibleMenus.value;
            return {initialReads, repeatedReads, elapsedMs, refreshed: refreshed[0].menu.menuId};
        }""")
        print('sidebar index:', json.dumps(result))
        self.assertEqual(result['repeatedReads'], 0)
        self.assertEqual(result['refreshed'], 'replacement')

    def mount_platform(self):
        self.page.evaluate("""async () => {
            const {createApp, h, ref} = window.Vue;
            const {default: Sidebar} = await import(window.workspace + 'apps/platform/src/components/PlatformSidebar.vue');
            const collapsed = ref(false);
            window.sidebarCollapsed = collapsed;
            window.selected = null;
            const menus = [{menuId: 1, name: '主菜单', pages: [{pageId: 11, name: '直属页面'}], children: [
                {menuId: 2, name: '子菜单', pages: [{pageId: 21, name: '子页面'}], children: [
                    {menuId: 3, name: '孙菜单', pages: [{pageId: 31, name: '孙页面'}]}]}
            ]}, {menuId: 4, name: '其他菜单', pages: [{pageId: 41, name: '其他页面'}]}];
            createApp({setup: () => () => h(Sidebar, {
                collapsed: collapsed.value, 'onUpdate:collapsed': value => {collapsed.value = value},
                systems: [{systemId: 1, code: 'IBP', name: '业务平台'}], selectedSystemId: '1',
                selectedPageId: '', menus, favorites: [], onSelectPage: (menu, page) => {window.selected = page.pageId}
            })}).mount('#fixture');
        }""")
        expect(self.page.get_by_role('button', name='主菜单', exact=True)).to_be_visible()

    def test_nested_menus_reuse_dom_and_animate_as_one_branch(self):
        self.mount_platform()
        self.page.evaluate("""() => {window.originalChild = [...document.querySelectorAll('.platform-page-link__text')]
            .find(label => label.textContent.trim() === '子页面').parentElement}""")
        trigger = self.page.get_by_role('button', name='主菜单', exact=True)
        trigger.click()
        expect(self.page.get_by_role('button', name='孙页面', exact=True)).to_be_hidden()
        expect(self.page.get_by_role('button', name='其他页面', exact=True)).to_be_visible()
        trigger.click()
        expect(self.page.get_by_role('button', name='孙页面', exact=True)).to_be_visible()
        same = self.page.evaluate("""() => window.originalChild === [...document.querySelectorAll('.platform-page-link__text')]
            .find(label => label.textContent.trim() === '子页面').parentElement""")
        self.assertTrue(same)
        self.page.get_by_role('button', name='子页面', exact=True).click()
        self.assertEqual(self.page.evaluate('window.selected'), 21)
        self.assertEqual(self.errors, [])

    def test_rapid_reversals_and_reduced_motion(self):
        self.mount_platform()
        trigger = self.page.get_by_role('button', name='主菜单', exact=True)
        for _ in range(5):
            trigger.dispatch_event('click')
            self.page.wait_for_timeout(35)
        expect(self.page.get_by_role('button', name='孙页面', exact=True)).to_be_hidden()
        self.page.emulate_media(reduced_motion='reduce')
        trigger.click()
        expect(self.page.get_by_role('button', name='孙页面', exact=True)).to_be_visible()
        self.page.evaluate('window.sidebarCollapsed.value = true')
        expect(self.page.get_by_role('button', name='孙页面', exact=True)).to_be_hidden()
        self.page.evaluate('window.sidebarCollapsed.value = false')
        expect(self.page.get_by_role('button', name='孙页面', exact=True)).to_be_visible()
        self.assertEqual(self.errors, [])

    def test_whole_branch_height_changes_gradually_without_remounting(self):
        self.mount_platform()
        result = self.page.evaluate("""async () => {
            const root = document.querySelector('.sidebar-menu');
            const trigger = root.querySelector('.platform-menu__trigger');
            const content = root.querySelector('.sidebar-collapse');
            const initial = content.getBoundingClientRect().height;
            let removed = 0;
            const observer = new MutationObserver(records => {
                for (const record of records) {removed += record.removedNodes.length}
            });
            observer.observe(root, {childList: true, subtree: true});
            trigger.click();
            const heights = [];
            const start = performance.now();
            while (performance.now() - start < 240) {
                await new Promise(requestAnimationFrame);
                heights.push(content.getBoundingClientRect().height);
            }
            observer.disconnect();
            return {initial, heights, removed};
        }""")
        self.assertTrue(any(1 < height < result['initial'] - 1 for height in result['heights']), result)
        self.assertEqual(result['heights'][-1], 0)
        self.assertEqual(result['removed'], 0)
        self.assertEqual(self.errors, [])

    def test_search_reopens_ancestors_and_keeps_other_branch_state(self):
        self.mount_platform()
        self.page.get_by_role('button', name='子菜单', exact=True).click()
        self.page.get_by_role('button', name='主菜单', exact=True).click()
        expect(self.page.get_by_role('button', name='孙页面', exact=True)).to_be_hidden()
        search = self.page.get_by_role('searchbox', name='搜索页面')
        search.fill('孙页面')
        # 搜索结果由公共索引生成，选择时应展开整条祖先路径。
        self.page.get_by_role('option').filter(has_text='孙页面').click()
        expect(self.page.get_by_role('button', name='孙页面', exact=True)).to_be_visible()
        self.assertEqual(self.page.evaluate('window.selected'), 31)
        self.assertEqual(self.errors, [])

    def test_system_sidebar_nested_menus_and_page_toggles(self):
        self.page.evaluate(r"""async () => {
            const {createApp, h} = window.Vue;
            const componentPath = '/hk/system/src/components/PermissionSidebar.vue';
            const source = await (await fetch(componentPath)).text();
            const routerPath = source.match(/from "([^"]*vue-router[^\"]*)"/)[1];
            const {createRouter, createMemoryHistory} = await import(routerPath);
            const storage = await import(window.workspace + 'packages/core/src/storage.js');
            storage.setUserProfile({userId: 1, userName: 'admin'});
            storage.setPermissionResourceSnapshot({systems: [{systemId: 1, name: '系统平台', code: 'system',
                menus: [{menuId: 1, name: '系统主菜单', pages: [], children: [{menuId: 2, name: '系统子菜单',
                    pages: [{pageId: 1, name: '父页面', path: 'parent', children: [
                        {pageId: 2, name: '下级页面', path: 'child'}]}]}]}]}]}, 1);
            const {default: Sidebar} = await import(componentPath);
            const router = createRouter({history: createMemoryHistory(), routes: [
                {path: '/:pathMatch(.*)*', component: {render: () => null}}]});
            await router.push('/');
            window.fixtureRouter = router;
            createApp({setup: () => () => h(Sidebar)}).use(router).mount('#fixture');
        }""")
        nested = self.page.get_by_role('link', name='下级页面', exact=True)
        expect(nested).to_be_visible()
        self.page.get_by_role('button', name='收拢父页面', exact=True).click()
        expect(nested).to_be_hidden()
        self.page.get_by_role('button', name='展开父页面', exact=True).click()
        expect(nested).to_be_visible()
        root = self.page.locator('.permission-menu__trigger').filter(has_text='系统主菜单')
        root.click()
        expect(nested).to_be_hidden()
        root.click()
        expect(nested).to_be_visible()
        nested.click()
        self.assertEqual(self.page.evaluate('window.fixtureRouter.currentRoute.value.path'), '/child')
        self.assertEqual(self.errors, [])


if __name__ == '__main__':
    unittest.main(verbosity=2)
