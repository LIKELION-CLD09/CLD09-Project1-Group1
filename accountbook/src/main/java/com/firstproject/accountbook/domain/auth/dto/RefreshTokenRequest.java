/*
작성일: 2026-12-01
작성자: Copilot
설명: 토큰 재발급과 로그아웃 요청에 사용할 리프레시 토큰을 전달하고 검증한다.
*/
package com.firstproject.accountbook.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(@NotBlank String refreshToken) { // 리프레시 토큰 필수
}
