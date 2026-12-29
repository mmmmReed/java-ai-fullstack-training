package com.coach.prompt.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3 接口文档基础信息配置。
 * 启动项目后浏览器打开 http://localhost:8080/swagger-ui.html 即可在线调试所有接口！
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI promptOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Prompt 模板管理 API")
                        .description("S5 周末里程碑：统一返回体 + 全局异常处理 + 完整 CRUD")
                        .version("v1.0.0"));
    }
}
