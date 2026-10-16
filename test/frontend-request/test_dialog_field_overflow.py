"""验证公共弹框中的长文本不会挤压相邻控件；所有数据均为本地测试数据。"""
import unittest

from playwright.sync_api import expect, sync_playwright


class DialogFieldOverflowTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.playwright = sync_playwright().start()
        cls.browser = cls.playwright.chromium.launch(headless=True, channel="msedge")

    @classmethod
    def tearDownClass(cls):
        cls.browser.close()
        cls.playwright.stop()

    def setUp(self):
        self.context = self.browser.new_context(viewport={"width": 1280, "height": 900})
        self.page = self.context.new_page()
        self.errors = []
        self.page.on("pageerror", lambda error: self.errors.append(str(error)))
        self.page.route("**/dialog-overflow-test", lambda route: route.fulfill(
            content_type="text/html", body='<html><body><div id="fixture"></div></body></html>'))
        self.page.goto("http://localhost:9305/hk/system/dialog-overflow-test")

    def tearDown(self):
        self.context.close()

    def mount_dialog(self, organization=True):
        self.page.evaluate(r"""async (organization) => {
            const base = '/hk/system/';
            const componentPath = base + 'src/components/SystemDialog.vue';
            const source = await (await fetch(componentPath)).text();
            const vuePath = source.match(/from "([^"]*\/vue\.js[^\"]*)"/)[1];
            const {createApp, h, ref} = await import(vuePath);
            const root = base + '@fs/C:/project/hk/hk-ui-next/';
            const [{default: OrganizationDialog}, {default: Dialog}, {default: Select}] = await Promise.all([
                import(root + 'apps/basic-data/src/components/OrganizationFormDialog.vue'),
                import(componentPath),
                import(base + 'src/components/SystemSelectField.vue'),
                import(root + 'packages/ui/src/theme.css'),
                import(base + 'src/assets/system-ui.css')
            ]);
            const longLabel = '测试-北方工业集团（TEST_ORG_20261016_A54CA5_R1）'.repeat(4);
            const value = ref([1, 2]);
            window.saved = null;
            createApp({setup() {
                return () => organization ? h(OrganizationDialog, {
                    open: true, loading: false, title: '新增子组织', errorMessage: '',
                    modelValue: {parentId: 10, orgCode: '', orgName: '', status: '0'},
                    options: [{id: 10, orgName: longLabel, orgCode: 'TEST_ORG'}],
                    onSubmit: (payload) => {window.saved = payload}
                }) : h(Dialog, {open: true, title: '编辑资料'}, {
                    default: () => h('div', {class: 'system-dialog-grid'}, [
                        h('label', {class: 'system-dialog-field'}, [h('span', '多选字段'),
                            h(Select, {multiple: true, modelValue: value.value,
                                'onUpdate:modelValue': (v) => {value.value = v},
                                options: [{value: 1, label: longLabel}, {value: 2, label: longLabel}]})]),
                        h('label', {class: 'system-dialog-field'}, [h('span', '相邻输入'),
                            h('input', {class: 'system-input', value: longLabel})])
                    ])
                });
            }}).mount('#fixture');
        }""", organization)
        expect(self.page.locator('.system-dialog-panel')).to_be_visible()

    def assert_fields_contained(self):
        geometry = self.page.evaluate("""() => {
            const body = document.querySelector('.system-dialog-body');
            const select = document.querySelector('.system-select');
            const trigger = select.querySelector('.system-select__trigger');
            const value = select.querySelector('.system-select__value');
            const field = select.parentElement;
            const rect = field.getBoundingClientRect();
            const controls = [...document.querySelectorAll('.system-dialog-body input, .system-select__trigger')];
            return {
                triggerRight: trigger.getBoundingClientRect().right, fieldRight: rect.right,
                triggerLeft: trigger.getBoundingClientRect().left, fieldLeft: rect.left,
                overflowingText: value.scrollWidth > value.clientWidth,
                textOverflow: getComputedStyle(value).textOverflow,
                bodyOverflow: body.scrollWidth - body.clientWidth,
                controlsContained: controls.every(control => {
                    const owner = control.closest('label').getBoundingClientRect();
                    const bounds = control.getBoundingClientRect();
                    return bounds.left >= owner.left - 1 && bounds.right <= owner.right + 1;
                })
            };
        }""")
        self.assertLessEqual(geometry['triggerRight'], geometry['fieldRight'] + 1, geometry)
        self.assertGreaterEqual(geometry['triggerLeft'], geometry['fieldLeft'] - 1, geometry)
        self.assertLessEqual(geometry['bodyOverflow'], 1, geometry)
        self.assertTrue(geometry['controlsContained'], geometry)
        self.assertTrue(geometry['overflowingText'], geometry)
        self.assertEqual(geometry['textOverflow'], 'ellipsis')

    def test_long_parent_does_not_cover_status_and_submits_selected_id(self):
        self.mount_dialog()
        self.assert_fields_contained()
        status = self.page.get_by_role('switch')
        status.click()
        self.page.locator('.system-select__trigger').click()
        expect(self.page.get_by_role('listbox')).to_be_visible()
        self.page.get_by_role('option', name='根组织', exact=True).click()
        self.page.get_by_role('button', name='保存', exact=True).click()
        saved = self.page.evaluate('window.saved')
        self.assertEqual(saved['parentId'], 0)
        self.assertEqual(saved['status'], '1')
        self.assertEqual(self.errors, [])

    def test_long_parent_at_narrow_viewport(self):
        self.page.set_viewport_size({"width": 480, "height": 850})
        self.mount_dialog()
        self.assert_fields_contained()
        self.assertEqual(self.errors, [])

    def test_shared_multiple_select_and_native_input(self):
        self.mount_dialog(organization=False)
        for width in (1280, 800, 480):
            with self.subTest(width=width):
                self.page.set_viewport_size({"width": width, "height": 900})
                self.assert_fields_contained()
        clear = self.page.get_by_role('button', name='清除', exact=True)
        expect(clear).to_be_visible()
        clear.click()
        expect(self.page.locator('.system-select__value')).to_have_text('请选择')
        self.assertEqual(self.errors, [])


if __name__ == '__main__':
    unittest.main(verbosity=2)
