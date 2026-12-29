package com.coach.hello;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 应用入口类（类比 Node.js 的 main.ts / app.ts）
 *
 * 注意：@SpringBootApplication 所在包（com.coach.hello）是组件扫描的根包，
 * 它会自动扫描同级及所有子包（如 com.coach.hello.controller）下的组件。
 */
@SpringBootApplication
public class HelloApplication {

    public static void main(String[] args) {
        SpringApplication.run(HelloApplication.class, args);
    }
}
