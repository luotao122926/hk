"""验证已授权页面刷新不会被宿主误判为无权限。"""
import copy
import unittest

from playwright.sync_api import sync_playwright, expect
from test_items_layout import RESOURCE, USER, seed


class PlatformRefreshTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.playwright = sync_playwright().start()
        cls.browser = cls.playwright.chromium.launch(headless=True, channel="msedge")

    @classmethod
    def tearDownClass(cls):
        cls.browser.close()
        cls.playwright.stop()

    def test_authorized_page_survives_refresh_without_old_tabs(self):
        for route_name, root in [("items", ".material-page"), ("customers", ".customer-page")]:
            with self.subTest(route=route_name):
                context = self.browser.new_context()
                seed(context)
                page = context.new_page()
                resource = copy.deepcopy(RESOURCE)
                template = resource["systems"][0]["menus"][0]["pages"][0]
                resource["systems"][0]["menus"][0]["pages"] = [
                    {**template, "pageId": index + 20, "path": name, "routeName": name, "name": name}
                    for index, name in enumerate(["items", "customers"])]
                def respond(route):
                    if route.request.url.split("?")[0].endswith("/system/user/getInfo"):
                        route.fulfill(json={"code": 200, "user": USER, "permissionResource": resource,
                                            "tenantIds": [1], "defaultTenantId": 1})
                    else:
                        route.fulfill(json={"code": 200, "data": [], "rows": [], "total": 0})
                page.route("**/hk/api/**", respond)
                page.goto("http://localhost:9300/hk/" + route_name)
                page.wait_for_load_state("networkidle")
                expect(page.locator(root)).to_be_visible()
                other = "customers" if route_name == "items" else "items"
                sidebar = page.get_by_role("navigation", name="业务菜单")
                sidebar.get_by_role("button", name=other, exact=True).click()
                sidebar.get_by_role("button", name=route_name, exact=True).click()
                expect(page.locator('[data-tab-id]')).to_have_count(2)
                page.reload()
                page.wait_for_load_state("networkidle")
                expect(page.locator(root)).to_be_visible()
                expect(page.locator('[data-tab-id]')).to_have_count(1)
                expect(page.get_by_text("当前账号没有可访问的业务页面", exact=True)).to_have_count(0)
                page.get_by_role("button", name="关闭" + route_name, exact=True).click()
                expect(page.locator(root)).to_have_count(0)
                expect(page.get_by_text("请选择左侧菜单或点击首页打开页面", exact=True)).to_be_visible()
                page.get_by_role("button", name="返回首页", exact=True).click()
                expect(page.locator('.material-page')).to_be_visible()
                context.close()

    def test_account_without_pages_still_shows_permission_empty_state(self):
        context = self.browser.new_context()
        seed(context)
        page = context.new_page()
        def respond(route):
            if route.request.url.split("?")[0].endswith("/system/user/getInfo"):
                route.fulfill(json={"code": 200, "user": USER, "permissionResource": {"systems": []}})
            else:
                route.fulfill(json={"code": 200, "data": [], "rows": [], "total": 0})
        page.route("**/hk/api/**", respond)
        page.goto("http://localhost:9300/hk/")
        page.wait_for_load_state("networkidle")
        expect(page.get_by_text("当前账号没有可访问的业务页面", exact=True)).to_be_visible()
        context.close()


if __name__ == "__main__":
    unittest.main(verbosity=2)
