package com.hk.integration;

import com.hk.common.security.config.annotation.EnableCustomConfig;
import com.hk.common.security.feign.FeignAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 第三方接口集成服务启动入口。
 *
 * @author hk
 * @date 2026-08-05 00:00:00
 */
@EnableCustomConfig
@EnableFeignClients(basePackages = "com.hk", defaultConfiguration = FeignAutoConfiguration.class)
@SpringBootApplication
@MapperScan(basePackages = "com.hk.integration.mapper")
public class HkIntegrationApplication {

    /**
     * 启动第三方接口集成服务。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HkIntegrationApplication.class, args);
        System.out.println("integration started successfully");
    }
}
