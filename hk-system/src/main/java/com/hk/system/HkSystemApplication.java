package com.hk.system;

import com.hk.common.security.annotation.EnableCustomConfig;
import com.hk.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 绯荤粺妯″潡
 *
 * @author hk
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class HkSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(HkSystemApplication.class, args);
        System.out.println("(鈾モ棤鈥库棤)锞夛緸  huake 绯荤粺妯″潡鍚姩鎴愬姛   醿?麓凇`醿?锞?);
    }
}
