package com.hk.auth;

import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 认证授权中心
 *
 * @author hk
 */
@EnableRyFeignClients
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class HkAuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkAuthApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  huake 认证授权中心启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
