"""验证真实 Vite 页面初始化及公共请求层的错误弹框。"""

import json
import os
import unittest

from playwright.sync_api import sync_playwright, expect


class ErrorPromptTest(unittest.TestCase):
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
        self.context.add_init_script("""
            document.cookie = 'hk-next-access-token=error-prompt-test; path=/';
            localStorage.setItem('hk-render-performance', 'false');
        """)
        self.page = self.context.new_page()

    def tearDown(self):
        self.context.close()

    def check_initialization_error(self, status, content_type, body, message, platform=False):
        def respond(route):
            if route.request.url.split("?")[0].endswith("/system/user/getInfo"):
                route.fulfill(status=status, content_type=content_type, body=body)
            else:
                route.fulfill(json={"code": 200, "data": [], "rows": [], "total": 0})

        self.page.route("**/hk/api/**", respond)
        origin = os.environ.get("HK_PLATFORM_ORIGIN" if platform else "HK_SYSTEM_ORIGIN",
                                "http://localhost:9300" if platform else "http://localhost:9305")
        self.page.goto(origin + ("/hk/" if platform else "/hk/system/workspace"))
        self.page.wait_for_load_state("networkidle")
        dialog = self.page.get_by_role("alertdialog")
        expect(dialog).to_be_visible()
        expect(dialog).to_contain_text(message)
        self.assertNotIn("/auth/login", self.page.url)
        self.page.keyboard.press("Escape")
        self.page.locator(".system-prompt-mask").click(position={"x": 2, "y": 2})
        expect(dialog).to_be_visible()
        dialog.get_by_role("button", name="确认", exact=True).click()
        expect(dialog).to_have_count(0)

    def test_system_initialization_http_500(self):
        self.check_initialization_error(500, "application/json",
                                        json.dumps({"msg": "初始化加载失败，请联系管理员"}),
                                        "初始化加载失败，请联系管理员")

    def test_system_initialization_empty_500(self):
        self.check_initialization_error(500, "application/json", "", "HTTP 500")

    def test_system_initialization_malformed_500(self):
        self.check_initialization_error(500, "application/json", "{", "HTTP 500")

    def test_system_initialization_business_500(self):
        self.check_initialization_error(200, "application/json",
                                        json.dumps({"code": 500, "msg": "业务初始化失败"}),
                                        "业务初始化失败")

    def test_platform_initialization_http_500(self):
        self.check_initialization_error(500, "application/json",
                                        json.dumps({"msg": "平台初始化失败"}),
                                        "平台初始化失败", platform=True)

    def test_common_request_entries_share_prompt_queue(self):
        self.check_initialization_error(500, "application/json", "{}", "HTTP 500")
        self.page.route("**/hk/api/system/prompt-test/**", lambda route: route.fulfill(
            status=500, content_type="application/json", body='{"msg":"共享请求错误"}'))
        base = "/hk/system/@fs/C:/project/hk/hk-ui-next/packages/core/src/"
        for filename in ("request.ts", "request.js"):
            with self.subTest(filename=filename):
                errors = self.page.evaluate("""async ({base, filename}) => {
                    const {request} = await import(base + filename);
                    return Promise.all([1, 2].map(async () => {
                        try {
                            await request({path:'/system/prompt-test/list'});
                        } catch (error) {
                            return error.message;
                        }
                    }));
                }""", {"base": base, "filename": filename})
                self.assertEqual(errors, ["共享请求错误", "共享请求错误"])
                dialog = self.page.get_by_role("alertdialog")
                expect(dialog).to_have_count(1)
                expect(dialog).to_contain_text("共享请求错误")
                dialog.get_by_role("button", name="确认", exact=True).click()
                expect(dialog).to_have_count(0)
        self.page.evaluate("""async base => {
            const {request} = await import(base + 'request.ts');
            await request({path:'/system/prompt-test/list', showError:false}).catch(() => {});
        }""", base)
        expect(self.page.get_by_role("alertdialog")).to_have_count(0)
        self.page.evaluate("""async base => {
            const {showError} = await import(base + 'index.ts');
            void showError('页面公共提示');
        }""", base)
        dialog = self.page.get_by_role("alertdialog")
        expect(dialog).to_contain_text("页面公共提示")
        dialog.get_by_role("button", name="确认", exact=True).click()


if __name__ == "__main__":
    unittest.main(verbosity=2)
