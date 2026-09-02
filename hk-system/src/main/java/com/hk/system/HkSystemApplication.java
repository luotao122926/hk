package com.hk.system;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 系统模块
 *
 * @author hk
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@ComponentScan(basePackages = {"com.hk.system", "com.hk.common"})
@MapperScan(basePackages = {"com.hk.system.mapper", "com.hk.common"})
public class HkSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkSystemApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  huake 系统模块启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
