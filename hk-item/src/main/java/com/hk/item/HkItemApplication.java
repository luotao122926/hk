package com.hk.item;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 条目服务启动入口。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class HkItemApplication {

    /**
     * 启动条目服务。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HkItemApplication.class, args);
        System.out.println("hk-item started successfully");
    }
}
