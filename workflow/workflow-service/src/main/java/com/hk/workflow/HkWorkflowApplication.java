package com.hk.workflow;

import com.hk.common.security.config.annotation.EnableCustomConfig;
import com.hk.common.security.feign.FeignAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 中心工作流服务启动入口。
 *
 * @author hk
 * @date 2026-09-28 13:38:53
 */
@EnableCustomConfig
@EnableFeignClients(basePackages = "com.hk", defaultConfiguration = FeignAutoConfiguration.class)
@SpringBootApplication
public class HkWorkflowApplication {

    /**
     * 启动中心工作流服务。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HkWorkflowApplication.class, args);
        System.out.println("workflow-service started successfully");
    }
}
