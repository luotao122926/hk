package com.hk.job;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 定时任务
 *
 * @author hk
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class HkJobApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkJobApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  huake 定时任务模块启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
