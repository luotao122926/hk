package com.hk.basicdata;

import com.hk.common.security.config.annotation.EnableCustomConfig;
import com.hk.common.security.feign.FeignAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 基础数据服务启动入口。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@EnableCustomConfig
@EnableFeignClients(basePackages = "com.hk", defaultConfiguration = FeignAutoConfiguration.class)
@SpringBootApplication
@MapperScan(basePackages = "com.hk.basicdata.*.mapper")
public class HkBasicDataApplication {

    /**
     * 启动基础数据服务。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HkBasicDataApplication.class, args);
        System.out.println("basic-data started successfully");
    }
}
