/*
작성일: 2026-12-01
작성자: 최용건
설명: 로그인 성공 시 액세스 토큰과 리프레시 토큰을 전달한다.
*/
package com.firstproject.accountbook.domain.auth.dto;

public record LoginResponse(String accessToken, String refreshToken) {
}
