package com.hk.algorithm;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 算法模块
 *
 * @author hk
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@ComponentScan(basePackages = {"com.hk.algorithm", "com.hk.common"})
@MapperScan(basePackages = {"com.hk.algorithm.mapper", "com.hk.common"})
public class HkAlgorithmApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkAlgorithmApplication.class, args);
        System.out.println("hk-algorithm started successfully");
    }
}
