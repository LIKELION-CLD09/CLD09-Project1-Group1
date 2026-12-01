/*
작성일: 2026-11-27
작성자: Copilot
설명: Swagger UI의 JWT Bearer 인증 방식을 정의하고,
      공개 경로를 제외한 API에 인증 요구사항을 표시한다.
*/
package com.firstproject.accountbook.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.PathContainer;
import org.springframework.web.util.pattern.PathPatternParser;

@Configuration
public class SwaggerConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    // Swagger UI의 Authorize 버튼에 JWT Bearer 인증 방식 등록
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }

    // 보안 설정의 공개 경로는 제외하고, 별도 인증 설정이 없는 API에 Bearer 인증 적용
    @Bean
    public OpenApiCustomizer bearerAuthCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().forEach((path, pathItem) -> {
                boolean publicPath = !SecurityConfig.LOGOUT_PATH.equals(path) && SecurityConfig.PUBLIC_PATHS.stream()
                        .anyMatch(pattern -> PathPatternParser.defaultInstance.parse(pattern)
                                .matches(PathContainer.parsePath(path)));
                if (!publicPath) {
                    pathItem.readOperations().stream()
                            .filter(operation -> operation.getSecurity() == null)
                            .forEach(operation -> operation.addSecurityItem(
                                    new SecurityRequirement().addList(BEARER_AUTH)));
                }
            });
        };
    }
}
