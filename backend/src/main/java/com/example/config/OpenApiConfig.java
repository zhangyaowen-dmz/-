package com.example.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${spring.application.name:project-template}")
    private String applicationName;

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title(applicationName + " API")
                        .version("1.0.0")
                        .description("Spring Boot 3 + Vue3 项目模板后端API文档\n\n" +
                                "## 文档说明\n" +
                                "- 所有接口统一使用 `POST` 或 `GET` 方法\n" +
                                "- 请求头需要携带 `Authorization: Bearer <token>`\n" +
                                "- 响应格式统一为 `{code, message, data, timestamp}`\n\n" +
                                "## 状态码说明\n" +
                                "- 200: 请求成功\n" +
                                "- 400: 参数错误\n" +
                                "- 401: 未认证\n" +
                                "- 403: 无权限\n" +
                                "- 404: 资源不存在\n" +
                                "- 500: 服务器错误")
                        .contact(new Contact()
                                .name("开发团队")
                                .email("dev@example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("开发环境"),
                        new Server()
                                .url("https://test-api.example.com")
                                .description("测试环境"),
                        new Server()
                                .url("https://api.example.com")
                                .description("生产环境")
                ))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
