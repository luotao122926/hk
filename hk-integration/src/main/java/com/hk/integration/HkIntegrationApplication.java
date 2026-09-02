package com.hk.integration;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 第三方接口集成服务启动入口。
 *
 * @author hk
 * @date 2026-08-05 00:00:00
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@ComponentScan(basePackages = {"com.hk.integration", "com.hk.common"})
@MapperScan(basePackages = {"com.hk.integration.mapper", "com.hk.common"})
public class HkIntegrationApplication {

    /**
     * 启动第三方接口集成服务。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HkIntegrationApplication.class, args);
        System.out.println("hk-integration started successfully");
    }
}
