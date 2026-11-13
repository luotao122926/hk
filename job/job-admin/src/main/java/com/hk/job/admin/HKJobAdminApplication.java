package com.hk.job.admin;

import com.hk.common.security.config.annotation.EnableCustomConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * HK-JOB 管理端应用启动类。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@SpringBootApplication
@EnableCustomConfig
public class HKJobAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(HKJobAdminApplication.class, args);
    }

}
