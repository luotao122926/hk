package com.hk.workflow.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 工作流表单安全策略配置。
 *
 * @author hk
 * @date 2026-09-21 20:30:00
 */
@Component
@ConfigurationProperties(prefix = "hk.workflow.form")
@Data
public class WorkflowFormProperties {

    /**
     * 允许作为表单选项数据源的完整网关路径。
     */
    private List<String> allowedApiPaths = new ArrayList<>(List.of(
            "/system/user/options",
            "/system/dept/options",
            "/system/role/options",
            "/system/post/options"));

    /**
     * 允许作为表单选项数据源的网关路径前缀。
     */
    private List<String> allowedApiPrefixes = new ArrayList<>();

    /**
     * 业务服务公开并允许表单引用的枚举缓存 Key。
     */
    private List<String> allowedEnumTypes = new ArrayList<>();
}
