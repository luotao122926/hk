package com.hk.job.admin.util;

import com.hk.common.core.utils.PropertiesUtils;
import com.hk.job.core.constant.ExecutorBlockStrategyEnum;
import com.hk.job.core.util.JobJsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Job 国际化资源工具。
 *
 * @author hk
 * @date 2026-09-15 10:20:00
 */
@Component
public class I18nUtil implements InitializingBean {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(I18nUtil.class);

    /**
     * 已完成 Spring 初始化的工具实例。
     */
    private static I18nUtil instance;

    /**
     * 当前语言的国际化资源缓存。
     */
    private static Properties properties;

    /**
     * 国际化语言标识。
     */
    @Value("${hk.job.i18n}")
    private String i18n;

    /**
     * 加载当前语言的国际化资源。
     *
     * @return 国际化资源
     */
    public static Properties loadI18nProp() {
        if (properties != null) {
            return properties;
        }
        String language = getInstance().getI18n();
        String i18nFile = MessageFormat.format("i18n/message_{0}.properties", language);
        properties = PropertiesUtils.loadFromClasspath(i18nFile);
        return properties;
    }

    /**
     * 获取指定键的国际化文本。
     *
     * @param key 国际化资源键
     * @return 国际化文本，工具尚未初始化时返回空
     */
    public static String getString(String key) {
        if (instance == null) {
            LOGGER.debug(">>>>>>>>>>> hk-job i18n fail, i18n not init.");
            return null;
        }
        return loadI18nProp().getProperty(key);
    }

    /**
     * 获取多个国际化文本并序列化为 JSON。
     *
     * @param keys 国际化资源键，为空时返回全部资源
     * @return 国际化文本 JSON，工具尚未初始化时返回空
     */
    public static String getMultString(String... keys) {
        if (instance == null) {
            LOGGER.debug(">>>>>>>>>>> hk-job i18n fail, i18n not init.");
            return null;
        }
        Map<String, String> result = new HashMap<>();
        Properties resources = loadI18nProp();
        if (keys != null && keys.length > 0) {
            for (String key : keys) {
                result.put(key, resources.getProperty(key));
            }
        } else {
            for (String key : resources.stringPropertyNames()) {
                result.put(key, resources.getProperty(key));
            }
        }
        return JobJsonUtils.toJson(result);
    }

    /**
     * 获取已初始化的工具实例。
     *
     * @return 工具实例
     */
    private static I18nUtil getInstance() {
        return instance;
    }

    /**
     * 初始化国际化工具和执行阻塞策略名称。
     */
    @Override
    public void afterPropertiesSet() {
        instance = this;
        initI18nEnum();
    }

    /**
     * 获取规范化后的国际化语言标识。
     *
     * @return 国际化语言标识
     */
    public String getI18n() {
        if (!Arrays.asList("zh_CN", "zh_TC", "en").contains(i18n)) {
            return "zh_CN";
        }
        return i18n;
    }

    /**
     * 初始化执行器阻塞策略的国际化名称。
     */
    private void initI18nEnum() {
        for (ExecutorBlockStrategyEnum item : ExecutorBlockStrategyEnum.values()) {
            item.setTitle(I18nUtil.getString("jobconf_block_".concat(item.name())));
        }
    }
}
