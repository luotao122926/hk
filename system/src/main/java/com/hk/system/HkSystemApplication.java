package com.hk.system;

import com.hk.common.security.config.annotation.EnableCustomConfig;
import com.hk.common.security.feign.FeignAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 系统模块
 *
 * @author hk
 */
@EnableCustomConfig
@EnableFeignClients(basePackages = "com.hk", defaultConfiguration = FeignAutoConfiguration.class)
@SpringBootApplication
@MapperScan(basePackages = "com.hk.system.*.mapper")
public class HkSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkSystemApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  huake 系统模块启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
