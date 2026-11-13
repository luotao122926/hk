package com.hk.mps;

import com.hk.common.security.config.annotation.EnableCustomConfig;
import com.hk.common.security.feign.FeignAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 主生产计划服务启动入口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@EnableCustomConfig
@EnableFeignClients(basePackages = "com.hk", defaultConfiguration = FeignAutoConfiguration.class)
@SpringBootApplication
public class HkMpsApplication {

    /**
     * 启动主生产计划服务。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HkMpsApplication.class, args);
        System.out.println("mps started successfully");
    }
}
