/*
작성일: 2026-12-01
작성자: 최용건
설명: 회원가입, 로그인, 토큰 재발급과 로그아웃 요청을 검증하고 공통 응답을 반환한다.
*/
package com.firstproject.accountbook.domain.auth.controller;

import com.firstproject.accountbook.domain.auth.dto.LoginRequest;
import com.firstproject.accountbook.domain.auth.dto.LoginResponse;
import com.firstproject.accountbook.domain.auth.dto.RefreshTokenRequest;
import com.firstproject.accountbook.domain.auth.dto.SignupRequest;
import com.firstproject.accountbook.domain.auth.dto.SignupResponse;
import com.firstproject.accountbook.domain.auth.service.AuthService;
import com.firstproject.accountbook.global.common.ApiResponse;
import com.firstproject.accountbook.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // 회원가입 후 생성된 회원 ID와 HTTP 201 상태를 반환
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignupResponse>> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(authService.signup(request)));
    }

    // 이메일과 비밀번호로 로그인하고 발급된 토큰을 반환
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    // 리프레시 토큰을 검증하고 새 액세스 토큰과 리프레시 토큰을 반환
    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok(authService.refresh(request.refreshToken()));
    }

    // 인증된 회원의 리프레시 토큰을 삭제하여 이후 재발급을 차단
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@AuthenticationPrincipal CustomUserDetails principal,
                                    @Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(principal.getUserId(), request.refreshToken());
        return ApiResponse.ok();
    }
}
