/*
작성일: 2026-11-27
작성자: 최용건
설명: Spring Security 보안 설정 클래스.
      JWT 기반의 무상태(Stateless) 인증 구조를 구성하며, CSRF/폼 로그인/HTTP Basic 인증을 비활성화하고
      인증·인가 예외 핸들러 및 JwtAuthenticationFilter를 보안 필터 체인에 등록한다.
*/
package com.firstproject.accountbook.global.config;

import com.firstproject.accountbook.global.security.JwtAccessDeniedHandler;
import com.firstproject.accountbook.global.security.JwtAuthenticationEntryPoint;
import com.firstproject.accountbook.global.security.JwtAuthenticationFilter;
import com.firstproject.accountbook.global.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;               // JWT 생성·검증 컴포넌트
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint; // 인증 실패(401) 처리기
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;           // 인가 실패(403) 처리기

    // 비밀번호 암호화 및 검증을 위한 BCrypt 빈 등록
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 로그인 시 이메일/비밀번호 인증을 수행하는 AuthenticationManager 빈 등록
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }

    // HTTP 요청 보안 필터 체인 구성
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
                // REST API + JWT 환경이므로 CSRF 보호 비활성화
                .csrf(AbstractHttpConfigurer::disable)
                // WebConfig에 정의된 CORS 설정 적용
                .cors(Customizer.withDefaults())
                // 세션을 생성/사용하지 않는 Stateless 정책 설정
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 기본 폼 로그인 및 HTTP Basic 인증 비활성화
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                // 인증/인가 실패 시 공통 JSON 응답을 내려주는 커스텀 핸들러 연결
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(jwtAccessDeniedHandler)
                )
                // URL 경로별 접근 권한 설정
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/logout").authenticated() // 로그아웃은 액세스 토큰 인증 필수
                        .requestMatchers(
                                "/api/auth/**",    // 회원가입, 로그인, 토큰 재발급 등 인증 API 허용
                                "/swagger-ui/**",  // Swagger UI 정적 리소스 허용
                                "/swagger-ui.html",
                                "/v3/api-docs/**", // OpenAPI 문서 엔드포인트 허용
                                "/error"           // 스프링 기본 에러 엔드포인트 허용
                        ).permitAll()
                        .anyRequest().authenticated() // 그 외 모든 요청은 JWT 인증 필수
                )
                // 서블릿 필터 중복 등록 방지를 위해 직접 생성한 JwtAuthenticationFilter를 UsernamePasswordAuthenticationFilter 앞에 배치
                .addFilterBefore(new JwtAuthenticationFilter(jwtTokenProvider), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
