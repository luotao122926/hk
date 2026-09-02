package com.hk.demand;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 需求模块
 *
 * @author hk
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@MapperScan(basePackages = "com.hk.demand.mapper")
public class HkDemandApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkDemandApplication.class, args);
        System.out.println("hk-demand started successfully");
    }
}
