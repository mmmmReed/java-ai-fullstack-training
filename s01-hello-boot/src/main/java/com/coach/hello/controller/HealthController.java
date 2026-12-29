package com.coach.hello.controller;

import java.time.OffsetDateTime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * S1 实战任务：完成下面两个 REST 接口
 *
 * 提示：
 * 1. @RestController = @Controller + @ResponseBody，方法返回的对象会自动序列化为 JSON。
 * 2. Java 21 的 record 非常像 TS 的 readonly interface，一行定义不可变数据载体。
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    // 示例 record（你也可以根据需要调整字段）
    public record HealthResponse(
            String status,
            String service,
            String javaVersion,
            String timestamp
    ) {}

    public record GreetResponse(
            String message,
            int length
    ) {}

    /**
     * 任务 1：实现 GET /api/health
     * 返回：
     * - status: "UP"
     * - service: "s01-hello-boot"
     * - javaVersion: System.getProperty("java.version")
     * - timestamp: OffsetDateTime.now().toString()
     */
    @GetMapping("/health")
    public HealthResponse health() {
        // TODO: 替换下面的占位返回值，构造并返回真实的 HealthResponse
        return new HealthResponse("UP", "s01-hello-boot",  System.getProperty("java.version"), OffsetDateTime.now().toString());
    }

    /**
     * 任务 2：实现 GET /api/greet?name=xxx
     * - 当不传 name 时，默认值为 "World"
     * - message 格式："Hello, " + name + "! Welcome to Spring Boot 3."
     * - length 为 name 的字符长度（提示：name.length()）
     */
    @GetMapping("/greet")
    public GreetResponse greet(@RequestParam(defaultValue = "World") String name) {
        // TODO: 替换下面的占位返回值
        return new GreetResponse("Hello, " + name + "! Welcome to Spring Boot 3.", name.length());
    }
}
