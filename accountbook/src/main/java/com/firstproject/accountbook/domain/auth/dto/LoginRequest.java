/*
작성일: 2026-12-01
작성자: 최용건
설명: 로그인 요청의 이메일과 비밀번호를 전달하고 입력값을 검증한다.
*/
package com.firstproject.accountbook.domain.auth.dto;

import com.firstproject.accountbook.global.validation.PasswordByteLimit;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Email @Size(max = 100) String email, // 필수 이메일, 최대 100자
        @NotBlank @PasswordByteLimit String password) { // 필수 비밀번호, UTF-8 기준 최대 72바이트
}
