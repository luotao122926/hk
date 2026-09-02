package com.hk.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 网关启动程序
 *
 * @author hk
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@ComponentScan(basePackages = {"com.hk.gateway", "com.hk.common"})
@MapperScan(basePackages = {"com.hk.gateway.mapper", "com.hk.common"})
public class HkGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkGatewayApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  huake 网关启动成功   ლ(´ڡ`ლ)ﾞ");
    }
}
