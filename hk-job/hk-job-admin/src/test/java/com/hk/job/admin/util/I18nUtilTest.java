package com.hk.job.admin.util;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Job 国际化资源工具测试。
 *
 * @author hk
 * @date 2026-09-15 10:20:00
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class I18nUtilTest {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(I18nUtilTest.class);

    /**
     * 验证单个、多个和全部国际化资源读取。
     */
    @Test
    public void test() {
        LOGGER.info(I18nUtil.getString("admin_name"));
        LOGGER.info(I18nUtil.getMultString("admin_name", "admin_name_full"));
        LOGGER.info(I18nUtil.getMultString());
    }
}
