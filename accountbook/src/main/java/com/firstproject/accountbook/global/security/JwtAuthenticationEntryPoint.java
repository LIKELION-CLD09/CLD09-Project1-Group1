/*
작성일: 2026-11-27
작성자: 최용건
설명: 인증되지 않은 사용자가 보호된 리소스에 접근할 때(401 Unauthorized) 호출되는 엔트리 포인트.
      JwtAuthenticationFilter가 요청 속성에 기록한 세부 ErrorCode(토큰 만료/유효하지 않음)가 있으면 해당 코드를 사용하고,
      토큰이 아예 없는 경우에는 기본 UNAUTHORIZED(A001) 코드로 ApiResponse JSON 응답을 작성한다.
*/
package com.firstproject.accountbook.global.security;

import com.firstproject.accountbook.global.common.ApiResponse;
import com.firstproject.accountbook.global.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper; // 공통 응답 객체를 JSON 문자열로 직렬화

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        // 필터에서 전달한 JWT 예외 코드가 있으면 우선 적용, 없으면 기본 인증 필요(A001) 사용
        Object exceptionAttr = request.getAttribute(JwtAuthenticationFilter.EXCEPTION_ATTRIBUTE);
        ErrorCode errorCode = (exceptionAttr instanceof ErrorCode code) ? code : ErrorCode.UNAUTHORIZED;

        // 401 상태 코드 및 UTF-8 JSON 응답 헤더 설정
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        // ApiResponse 형식으로 에러 본문 출력
        ApiResponse<Void> body = ApiResponse.error(errorCode);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
