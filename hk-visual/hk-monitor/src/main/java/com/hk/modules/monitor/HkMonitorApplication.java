package com.hk.modules.monitor;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 监控中心
 *
 * @author hk
 */
@EnableAdminServer
@SpringBootApplication
public class HkMonitorApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkMonitorApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  huake 监控中心启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
