package com.hk.item;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 条目模块
 *
 * @author hk
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class HkItemApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkItemApplication.class, args);
        System.out.println("hk-item started successfully");
    }
}
