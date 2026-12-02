/*
작성일: 2026-12-01
작성자: 최용건
설명: 회원가입에 필요한 회원 정보를 전달하고 입력 형식과 길이를 검증한다.
*/
package com.firstproject.accountbook.domain.auth.dto;

import com.firstproject.accountbook.global.validation.PasswordByteLimit;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank @Email @Size(max = 100) String email, // 필수 이메일, 최대 100자
        @NotBlank @PasswordByteLimit(minCharacters = 8) String password, // 최소 8자, UTF-8 기준 최대 72바이트
        @NotBlank @Size(max = 50) String name, // 필수 이름, 최대 50자
        @NotBlank @Pattern(regexp = "010-[0-9]{4}-[0-9]{4}", message = "휴대폰 번호는 010-1234-5678 형식이어야 합니다.")
        String phoneNumber) { // 하이픈이 포함된 010-xxxx-xxxx 형식
}
