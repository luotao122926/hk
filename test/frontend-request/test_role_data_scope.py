"""验证真实角色页面的数据权限错误提示与加载、保存状态。"""
import json
import unittest

from playwright.sync_api import sync_playwright, expect


class RoleDataScopeTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.playwright = sync_playwright().start()
        cls.browser = cls.playwright.chromium.launch(headless=True, channel="msedge")

    @classmethod
    def tearDownClass(cls):
        cls.browser.close()
        cls.playwright.stop()

    def setUp(self):
        self.context = self.browser.new_context()
        self.user = {"userId": 1, "userName": "admin", "userType": "00"}
        self.role = {"roleId": 2, "roleName": "普通角色", "roleKey": "common", "roleSort": 2, "status": "0"}
        self.resource = {"systems": [{"systemId": 1, "code": "system", "name": "系统管理平台", "menus": [{
            "menuId": 1, "name": "系统管理", "pages": [{"pageId": 2, "name": "角色管理", "path": "roles",
            "routeName": "roles", "columns": [], "btns": []}]}]}]}
        self.context.add_init_script("""
            document.cookie = 'hk-next-access-token=role-scope-test; path=/';
            localStorage.setItem('hk-render-performance', 'false');
            sessionStorage.setItem('hk-next-profile', %s);
            sessionStorage.setItem('hk-next-permission-resource', %s);
            sessionStorage.setItem('hk-next-permission-resource-owner', '1');
            sessionStorage.setItem('hk-next-permission-resource-expires-at', String(Date.now()+3600000));
        """ % (json.dumps(json.dumps(self.user)), json.dumps(json.dumps(self.resource))))
        self.page = self.context.new_page()
        self.errors = []
        self.page.on("pageerror", lambda error: self.errors.append(str(error)))
        self.mode = "success"
        self.save_requests = []
        self.page.route("**/hk/api/**", self.respond)

    def tearDown(self):
        self.context.close()

    def respond(self, route):
        path = route.request.url.split("?")[0]
        if path.endswith("/system/user/getInfo"):
            payload = {"code": 200, "user": self.user, "permissionResource": self.resource}
        elif path.endswith("/role/list"):
            payload = {"code": 200, "rows": [self.role], "total": 1}
        elif path.endswith("/role/getInfo/2"):
            payload = {"code": 200, "data": self.role}
        elif path.endswith("/role/deptTree/2"):
            payload = {"code": 200, "depts": [], "checkedKeys": []}
        elif path.endswith("/role/dataScope/metadata"):
            if self.mode == "load-http-error":
                route.fulfill(status=404, json={"code": 404, "msg": "数据权限元数据接口不存在"})
                return
            payload = {"code": 200, "data": {"pages": [], "columns": []}}
        elif path.endswith("/role/dataScope/2"):
            if route.request.method == "PUT":
                self.save_requests.append(route.request.post_data_json)
                if self.mode == "save-http-error":
                    route.fulfill(status=404, json={"code": 404, "msg": "保存数据权限接口不存在"})
                    return
                if self.mode == "save-business-error":
                    route.fulfill(json={"code": 404, "msg": "请求资源不存在"})
                    return
                payload = {"code": 200}
            else:
                payload = {"code": 200, "data": [{"id": 1, "scopeName": "本人数据", "dataScope": "5",
                    "deptIds": [], "includeChildren": False, "status": "0", "columns": []}]}
        else:
            payload = {"code": 200, "data": [], "resources": [], "checkedKeys": [], "rows": [], "total": 0}
        route.fulfill(json=payload)

    def open_scope(self):
        self.page.goto("http://localhost:9305/hk/system/roles")
        self.page.wait_for_load_state("networkidle")
        self.page.locator('.system-table-operation-cell').get_by_role('button', name='更多操作').click()
        self.page.get_by_role('button', name='数据权限', exact=True).click()
        expect(self.page.locator('.system-dialog-panel')).to_be_visible()

    def test_load_failure_prompts_and_disables_save_without_stuck_loading(self):
        self.mode = "load-http-error"
        self.open_scope()
        prompt = self.page.get_by_role('alertdialog')
        expect(prompt).to_contain_text('数据权限元数据接口不存在')
        prompt.get_by_role('button', name='确认', exact=True).click()
        dialog = self.page.locator('.system-dialog-panel')
        expect(dialog.get_by_role('button', name='保存数据权限', exact=True)).to_be_disabled()
        expect(dialog.get_by_role('button', name='添加规则', exact=True)).to_be_disabled()
        expect(dialog.get_by_text('正在加载或保存数据权限…')).to_have_count(0)
        self.assertEqual(self.save_requests, [])
        self.assertEqual(self.errors, [])

    def check_save_failure(self, mode, message):
        self.open_scope()
        self.mode = mode
        dialog = self.page.locator('.system-dialog-panel')
        dialog.get_by_role('button', name='保存数据权限', exact=True).click()
        prompt = self.page.get_by_role('alertdialog')
        expect(prompt).to_contain_text(message)
        prompt.get_by_role('button', name='确认', exact=True).click()
        expect(dialog).to_be_visible()
        expect(dialog.get_by_role('button', name='保存数据权限', exact=True)).to_be_enabled()
        expect(dialog.get_by_text(message, exact=True)).to_be_visible()
        self.assertEqual(len(self.save_requests), 1)
        self.assertEqual(self.save_requests[0][0]['scopeName'], '本人数据')
        self.mode = "success"
        dialog.get_by_role('button', name='保存数据权限', exact=True).click()
        expect(dialog).to_have_count(0)
        self.assertEqual(self.errors, [])

    def test_save_http_404_prompts_and_can_retry(self):
        self.check_save_failure('save-http-error', '保存数据权限接口不存在')

    def test_save_business_404_prompts_and_can_retry(self):
        self.check_save_failure('save-business-error', '请求资源不存在')


if __name__ == '__main__':
    unittest.main(verbosity=2)
