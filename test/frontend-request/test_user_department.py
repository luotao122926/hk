"""使用真实用户页面验证部门展示、字段权限及提交载荷。"""
import json
import unittest

from playwright.sync_api import sync_playwright, expect


class UserDepartmentTest(unittest.TestCase):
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
        self.profile = {"userId": 1, "userName": "admin", "userType": "00"}
        self.columns = []
        self.row = {"userId": 2, "userName": "user2", "nickName": "普通用户", "deptId": 10,
                    "dept": {"deptId": 10, "deptName": "研发部门"}, "status": "0"}
        self.saved = []
        self.password_requests = []
        self.page = self.context.new_page()
        self.errors = []
        self.page.on("pageerror", lambda error: self.errors.append(str(error)))
        self.page.route("**/hk/api/**", self.respond)

    def tearDown(self):
        self.context.close()

    def respond(self, route):
        path = route.request.url.split("?")[0]
        if path.endswith("/user/getInfo"):
            payload = {"code": 200, "user": self.profile, "permissionResource": self.resource}
        elif path.endswith("/user/list"):
            payload = {"code": 200, "rows": [self.row], "total": 1}
        elif path.endswith("/user/deptTree"):
            payload = {"code": 200, "data": [{"id": 10, "label": "研发部门"}, {"id": 20, "label": "财务部门"}]}
        elif path.endswith("/user/2"):
            payload = {"code": 200, "data": self.row, "posts": [], "roles": [], "postIds": [], "roleIds": []}
        elif path.endswith("/user/edit"):
            self.saved.append(route.request.post_data_json)
            self.row.update(self.saved[-1])
            self.row["dept"] = {"deptId": self.row["deptId"], "deptName": "财务部门"}
            payload = {"code": 200}
        elif path.endswith("/user/add") or path.endswith("/user/resetPwd"):
            self.password_requests.append(route.request.post_data_json)
            payload = {"code": 200}
        else:
            payload = {"code": 200, "data": [], "rows": [], "total": 0}
        route.fulfill(json=payload)

    def open_users(self):
        self.resource = {"systems": [{"systemId": 1, "code": "system", "name": "系统管理平台", "menus": [{
            "menuId": 1, "name": "系统管理", "pages": [{"pageId": 1, "name": "用户管理", "path": "users",
            "routeName": "users", "columns": self.columns, "btns": [{"btnId": 1, "name": "编辑"}]}]}]}]}
        self.context.add_init_script("""
            document.cookie = 'hk-next-access-token=user-dept-test; path=/';
            localStorage.setItem('hk-render-performance', 'false');
            sessionStorage.setItem('hk-next-profile', %s);
            sessionStorage.setItem('hk-next-permission-resource', %s);
            sessionStorage.setItem('hk-next-permission-resource-owner', %s);
            sessionStorage.setItem('hk-next-permission-resource-expires-at', String(Date.now()+3600000));
        """ % (json.dumps(json.dumps(self.profile)), json.dumps(json.dumps(self.resource)),
               json.dumps(str(self.profile["userId"]))))
        self.page.goto("http://localhost:9305/hk/system/users")
        self.page.wait_for_load_state("networkidle")
        self.page.get_by_role("button", name="编辑", exact=True).click()
        return self.page.locator(".system-dialog-panel")

    def test_admin_department_visible_and_submits_selected_id(self):
        dialog = self.open_users()
        field = dialog.locator('[data-column-code="deptId|deptName|dept"]')
        expect(field).to_be_visible()
        expect(field).to_contain_text("研发部门")
        field.locator('.system-select__trigger').click()
        self.page.get_by_role("option", name="财务部门", exact=True).click()
        dialog.get_by_role("button", name="提交", exact=True).click()
        expect(dialog).to_have_count(0)
        self.assertEqual(str(self.saved[0]["deptId"]), "20")
        self.assertNotIn("password", self.saved[0])
        expect(self.page.locator("tbody")).to_contain_text("财务部门")
        self.assertEqual(self.errors, [])

    def test_department_id_permission_keeps_name_selector_visible(self):
        self.profile = {"userId": 100, "userName": "hk", "userType": "00"}
        self.columns = [{"columnId": 1, "code": "deptId", "name": "部门编号", "dataType": "Number"}]
        dialog = self.open_users()
        expect(dialog.locator('[data-column-code="deptId|deptName|dept"]')).to_be_visible()
        self.assertEqual(self.errors, [])

    def test_api_excludes_password_only_for_profile_edit(self):
        self.open_users()
        self.page.evaluate("""async () => {
            const api = await import('/hk/system/@fs/C:/project/hk/hk-ui-next/packages/core/src/system-user-api.ts');
            await api.updateUser({userId: 2, nickName: '普通用户', deptId: 10, password: 'unexpected-password'});
            await api.createUser({userName: 'new-user', password: '123456'});
            await api.resetUserPassword(2, '123456');
        }""")
        self.assertNotIn("password", self.saved[0])
        self.assertEqual([entry["password"] for entry in self.password_requests], ["123456", "123456"])

    def test_without_department_permission_field_remains_hidden(self):
        self.profile = {"userId": 100, "userName": "hk", "userType": "00"}
        self.columns = [{"columnId": 1, "code": "userName", "name": "用户名", "dataType": "String"}]
        dialog = self.open_users()
        expect(dialog.locator('[data-column-code="deptId|deptName|dept"]')).to_have_count(0)
        self.assertEqual(self.errors, [])

    def test_shared_directive_respects_managed_field_container(self):
        self.open_users()
        result = self.page.evaluate("""async () => {
            const {vSystemColumnAccess} = await import('/hk/system/src/directives/systemColumnAccess.ts');
            const root = document.createElement('div');
            root.innerHTML = '<section class="system-dialog-panel"><h2>编辑用户</h2>'
                + '<div data-column-access-managed><label class="system-dialog-field"><span>部门</span></label></div>'
                + '<label class="system-dialog-field"><span>未授权字段</span></label></section>';
            document.body.append(root);
            vSystemColumnAccess.mounted(root, {value: {columns: [{code: 'deptId', name: '部门编号'}],
                loaded: true, unrestricted: false, showAssociationColumnsInTable: false, associationColumnCodes: []}});
            await new Promise(requestAnimationFrame);
            const fields = root.querySelectorAll('label');
            const result = {managedVisible: !fields[0].classList.contains('system-column-access-hidden'),
                unpermittedHidden: fields[1].classList.contains('system-column-access-hidden')};
            vSystemColumnAccess.unmounted(root);
            root.remove();
            return result;
        }""")
        self.assertEqual(result, {"managedVisible": True, "unpermittedHidden": True})


if __name__ == "__main__":
    unittest.main(verbosity=2)
