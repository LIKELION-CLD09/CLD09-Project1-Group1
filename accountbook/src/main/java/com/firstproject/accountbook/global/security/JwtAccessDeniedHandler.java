/*
작성일: 2026-11-27
작성자: 최용건
설명: 인증은 되었으나 해당 리소스에 대한 권한이 부족한 경우(403 Forbidden) 호출되는 인가 실패 핸들러.
      필터 체인 단계에서 발생한 AccessDeniedException을 가로채 공통 ApiResponse JSON 규격(A002)으로 응답한다.
*/
package com.firstproject.accountbook.global.security;

import com.firstproject.accountbook.global.common.ApiResponse;
import com.firstproject.accountbook.global.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper; // 공통 응답 객체를 JSON 문자열로 직렬화

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {

        ErrorCode errorCode = ErrorCode.ACCESS_DENIED;

        // 403 상태 코드 및 UTF-8 JSON 응답 헤더 설정
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        // ApiResponse 형식으로 에러 본문 출력
        ApiResponse<Void> body = ApiResponse.error(errorCode);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
