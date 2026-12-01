/*
작성일: 2026-12-01
작성자: 최용건
설명: 회원가입 성공 시 생성된 회원의 ID를 전달한다.
*/
package com.firstproject.accountbook.domain.auth.dto;

public record SignupResponse(Long userId) {
}
