package com.hk.auth;

import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 认证授权中心
 *
 * @author hk
 * @date 2026-08-14 16:39:55
 */
@EnableRyFeignClients
@EnableAsync
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@ComponentScan(basePackages = {"com.hk.auth", "com.hk.common"})
@MapperScan(basePackages = {"com.hk.auth.mapper", "com.hk.common"})
public class HkAuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkAuthApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  huake 认证授权中心启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
