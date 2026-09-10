package com.hk.algorithm;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 算法模块
 *
 * @author hk
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@MapperScan(basePackages = "com.hk.algorithm.mapper")
public class HkAlgorithmApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkAlgorithmApplication.class, args);
        System.out.println("hk-algorithm started successfully");
    }
}
