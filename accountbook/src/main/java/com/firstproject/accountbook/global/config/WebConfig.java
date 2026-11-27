/*
작성일: 2026-11-27
작성자: 최용건
설명: Spring MVC 웹 설정 클래스.
      프론트엔드(Next.js 로컬 개발 서버)와의 크로스 오리진 통신을 위한 전역 CORS 정책을 정의한다.
*/
package com.firstproject.accountbook.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // 모든 API 경로에 대해 허용 출처, HTTP 메서드, 헤더, 인증 정보 포함 여부를 설정
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 모든 엔드포인트에 CORS 적용
                .allowedOrigins(
                        "http://localhost:3000", // Next.js 로컬 개발 서버
                        "http://127.0.0.1:3000"
                )
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS") // 허용할 HTTP 메서드
                .allowedHeaders("*")     // 모든 요청 헤더 허용 (Authorization, Content-Type 등)
                .allowCredentials(true)  // 쿠키/인증 헤더 포함 요청 허용
                .maxAge(3600);           // Preflight(OPTIONS) 요청 캐시 시간 (초)
    }
}
