package com.hk.basicdata;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 基础数据服务启动入口。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@ComponentScan(basePackages = {"com.hk.basicdata", "com.hk.common"})
@MapperScan(basePackages = {"com.hk.basicdata.mapper", "com.hk.common"})
public class HkBasicDataApplication {

    /**
     * 启动基础数据服务。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HkBasicDataApplication.class, args);
        System.out.println("hk-basic-data started successfully");
    }
}
