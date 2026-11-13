package com.hk.algorithm;

import com.hk.common.security.config.annotation.EnableCustomConfig;
import com.hk.common.security.feign.FeignAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 算法模块
 *
 * @author hk
 */
@EnableCustomConfig
@EnableFeignClients(basePackages = "com.hk", defaultConfiguration = FeignAutoConfiguration.class)
@SpringBootApplication
@MapperScan(basePackages = "com.hk.algorithm.mapper")
public class HkAlgorithmApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkAlgorithmApplication.class, args);
        System.out.println("algorithm started successfully");
    }
}
