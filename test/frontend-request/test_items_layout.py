"""通过真实 Vite 页面检查物料主数据初始化布局，接口仅使用本地测试数据。"""
import json
import unittest
from pathlib import Path
from playwright.sync_api import sync_playwright, expect

COLUMNS = [
    ("materialCode", "物料代码"), ("materialName", "物料名称"),
    ("productGroupCode", "产品组代码"), ("productGroupName", "产品组名称"),
    ("manufacturingEnabled", "制造"), ("purchasingEnabled", "采购"),
    ("materialCategory", "物料类别"), ("unit", "单位"), ("grade", "等级"),
    ("packagingType", "包装类型"), ("manufacturingCycle", "制造周期"),
    ("purchasingCycle", "采购周期"), ("keyMaterial", "关键物料"),
    ("customSpecEnabled", "自定义规格"), ("status", "状态"), ("createTime", "创建时间")
]
RESOURCE = {"systems": [{"systemId": 2, "code": "IBP", "name": "业务平台", "menus": [
    {"menuId": 10, "name": "基础数据", "pages": [{
        "pageId": 20, "name": "物料主数据", "path": "items", "routeName": "items",
        "btns": [{"btnId": i + 1, "name": name} for i, name in enumerate(
            ["查询", "新增", "编辑", "删除", "重置", "导入", "导出"])],
        "columns": [{"columnId": i + 1, "code": code, "name": name,
                     "dataType": "STRING", "orderNum": i} for i, (code, name) in enumerate(COLUMNS)]
    }]}]}]}
USER = {"userId": 100, "userName": "layout-test", "userType": "01"}
OUTPUT = Path("C:/Users/PC/AppData/Local/Temp/hk-items-layout")


def seed(context):
    context.add_init_script("""
        document.cookie = 'hk-next-access-token=items-layout-test; path=/';
        localStorage.setItem('hk-render-performance', 'false');
        sessionStorage.setItem('hk-next-profile', %s);
        sessionStorage.setItem('hk-next-permission-resource', %s);
        sessionStorage.setItem('hk-next-permission-resource-owner', '100');
        sessionStorage.setItem('hk-next-permission-resource-expires-at', String(Date.now() + 3600000));
        sessionStorage.setItem('hk-next-permission-context', '{"systemId":2,"menuId":10,"pageId":20}');
        sessionStorage.setItem('hk-next-current-tenant-id', '1');
    """ % (json.dumps(json.dumps(USER)), json.dumps(json.dumps(RESOURCE))))


def respond(route):
    path = route.request.url.split("?")[0]
    if path.endswith("/system/user/getInfo"):
        route.fulfill(json={"code": 200, "user": USER, "permissionResource": RESOURCE,
                            "tenantIds": [1], "defaultTenantId": 1})
    elif path.endswith("/permission/resource"):
        route.fulfill(json={"code": 200, "data": RESOURCE})
    else:
        route.fulfill(json={"code": 200, "data": [], "rows": [], "total": 0})


def metrics(page):
    return page.locator(".material-page").evaluate("""root => {
        const info = element => {
            if (!element) { return null; }
            const rect = element.getBoundingClientRect(), style = getComputedStyle(element);
            return {x: rect.x, y: rect.y, width: rect.width, height: rect.height,
                display: style.display, padding: style.padding, gap: style.gap,
                background: style.backgroundColor, grid: style.gridTemplateColumns,
                font: style.fontSize, overflowX: style.overflowX};
        };
        return {root: info(root), filter: info(root.querySelector('.system-standard-filter-panel')),
            fields: [...root.querySelectorAll('.system-dynamic-query-bar__field')].map(info),
            bar: info(root.querySelector('.system-dynamic-query-bar')),
            results: info(root.querySelector('.system-standard-results-panel')),
            table: info(root.querySelector('table')),
            headers: [...root.querySelectorAll('th')].map(e => ({text:e.textContent, ...info(e)})),
            pagination: info(root.querySelector('.system-pagination')),
            body: {scroll: document.documentElement.scrollHeight, height: innerHeight}};
    }""")


class ItemsLayoutTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        OUTPUT.mkdir(exist_ok=True)
        cls.playwright = sync_playwright().start()
        cls.browser = cls.playwright.chromium.launch(headless=True, channel="msedge")

    @classmethod
    def tearDownClass(cls):
        cls.browser.close()
        cls.playwright.stop()

    def setUp(self):
        self.context = self.browser.new_context(viewport={"width": 1440, "height": 900})
        seed(self.context)
        self.page = self.context.new_page()
        self.errors = []
        self.page.on("pageerror", lambda error: self.errors.append(str(error)))
        self.page.route("**/hk/api/**", respond)

    def tearDown(self):
        self.context.close()

    def check_layout(self, expected_fields=3):
        state = metrics(self.page)
        self.assertEqual(len(state["fields"]), expected_fields)
        self.assertAlmostEqual(state["bar"]["width"], state["filter"]["width"] - 30, delta=2)
        for field in state["fields"]:
            self.assertGreater(field["width"], 45, "查询栏不能被外层网格压缩")
            self.assertGreaterEqual(field["x"], state["bar"]["x"])
            self.assertLessEqual(field["x"] + field["width"],
                                 state["bar"]["x"] + state["bar"]["width"] + 1)
        self.assertGreater(state["results"]["height"], 300)
        self.assertGreater(state["pagination"]["y"], state["results"]["y"] + 100)
        self.assertLessEqual(state["pagination"]["y"] + state["pagination"]["height"], 900)
        self.assertEqual(state["body"]["scroll"], state["body"]["height"])
        expect(self.page.locator('.material-page > header')).to_have_count(0)
        expect(self.page.locator('th[data-column-code="id"]')).to_have_count(0)
        self.assertEqual(self.errors, [])

    def test_platform_empty_and_responsive(self):
        self.page.goto("http://localhost:9300/hk/items")
        self.page.wait_for_load_state("networkidle")
        expect(self.page.get_by_text("暂无物料主数据", exact=True)).to_be_visible()
        for width in [1440, 1024, 768]:
            with self.subTest(width=width):
                self.page.set_viewport_size({"width": width, "height": 900})
                self.page.wait_for_timeout(150)
                self.check_layout()
                self.page.screenshot(path=str(OUTPUT / f"platform-{width}.png"))

    def test_standalone_uses_permission_columns_and_full_height(self):
        self.page.goto("http://localhost:9303/hk/basic-data/items")
        self.page.wait_for_load_state("networkidle")
        self.check_layout()
        self.page.screenshot(path=str(OUTPUT / "standalone.png"))

    def test_loading_rows_and_field_configuration(self):
        pending = []
        self.page.route("**/basic-data/item/list?*", lambda route: pending.append(route))
        self.page.goto("http://localhost:9300/hk/items", wait_until="domcontentloaded")
        expect(self.page.get_by_text("正在加载物料主数据...", exact=True)).to_be_visible()
        self.check_layout()
        pending.pop().fulfill(json={"code": 200, "rows": [{
            "id": 1, "materialCode": "M001", "materialName": "测试物料", "productGroupCode": "G01",
            "materialCategory": "FINISHED", "status": "0"
        }], "total": 1})
        expect(self.page.get_by_text("M001", exact=True)).to_be_visible()
        self.check_layout()
        operation = self.page.locator('td.system-table-operation-cell')
        expect(operation.get_by_role('button', name='编辑', exact=True)).to_be_visible()
        expect(operation.get_by_role('button', name='删除', exact=True)).to_be_visible()
        self.assertLessEqual(operation.bounding_box()['width'], 136)
        self.page.get_by_role('button', name='更多操作', exact=True).click()
        expect(self.page.get_by_role('button', name='导入', exact=True)).to_be_visible()
        expect(self.page.get_by_role('button', name='导出', exact=True)).to_be_visible()
        self.page.get_by_role('button', name='查询字段设置', exact=True).click()
        choices = self.page.locator('.query-field-dialog__item')
        expect(choices).to_have_count(len(COLUMNS))
        for index in range(3, 7):
            choices.nth(index).click()
        self.page.get_by_role('button', name='确定', exact=True).click()
        self.check_layout(expected_fields=7)
        fields = metrics(self.page)['fields']
        rows = {}
        for field in fields:
            rows.setdefault(round(field['y']), []).append(field)
        self.assertEqual(sorted(map(len, rows.values())), [2, 5])
        self.page.screenshot(path=str(OUTPUT / "platform-fields.png"))


if __name__ == "__main__":
    unittest.main(verbosity=2)
