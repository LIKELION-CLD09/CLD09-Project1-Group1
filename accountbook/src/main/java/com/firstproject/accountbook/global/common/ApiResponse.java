/*
작성일: 2026-11-27
작성자: 최용건
설명: 모든 REST API 응답을 일관된 JSON 구조로 감싸 반환하기 위한 공통 응답 래퍼 클래스.
      성공 여부(success), 응답 코드(code), 메시지(message), 실제 데이터(data), 응답 시각(timestamp)을 포함하며
      null 값인 필드는 JSON 직렬화 시 제외된다.
*/
package com.firstproject.accountbook.global.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.firstproject.accountbook.global.exception.ErrorCode;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL) // null인 필드(예: data가 없는 응답)는 JSON 출력에서 생략
public class ApiResponse<T> {

    private static final String SUCCESS_CODE = "SUCCESS"; // 성공 응답 시 사용되는 고정 코드

    private final boolean success;         // 요청 성공 여부 (true: 성공, false: 실패)
    private final String code;             // 비즈니스 응답 코드 (성공 시 "SUCCESS", 실패 시 ErrorCode.code)
    private final String message;          // 사용자/프론트엔드 안내 메시지
    private final T data;                  // 응답 페이로드 데이터 (없으면 null)
    private final LocalDateTime timestamp; // 응답 생성 시각

    // 정적 팩토리 메서드를 통해서만 생성하도록 private 생성자 사용
    private ApiResponse(boolean success, String code, String message, T data) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    // 데이터를 포함한 기본 성공 응답 생성
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, SUCCESS_CODE, "요청이 성공적으로 처리되었습니다.", data);
    }

    // 커스텀 메시지와 데이터를 포함한 성공 응답 생성
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, SUCCESS_CODE, message, data);
    }

    // 데이터 없이 기본 성공 응답 생성 (예: 삭제, 수정 완료 등)
    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, SUCCESS_CODE, "요청이 성공적으로 처리되었습니다.", null);
    }

    // 데이터 없이 커스텀 메시지만 포함한 성공 응답 생성
    public static ApiResponse<Void> okMessage(String message) {
        return new ApiResponse<>(true, SUCCESS_CODE, message, null);
    }

    // ErrorCode 기반 실패 응답 생성
    public static ApiResponse<Void> error(ErrorCode errorCode) {
        return new ApiResponse<>(false, errorCode.getCode(), errorCode.getMessage(), null);
    }

    // ErrorCode에 커스텀 메시지를 덮어쓴 실패 응답 생성
    public static ApiResponse<Void> error(ErrorCode errorCode, String message) {
        return new ApiResponse<>(false, errorCode.getCode(), message, null);
    }

    // ErrorCode와 상세 에러 데이터(예: 유효성 검증 필드 에러 목록)를 포함한 실패 응답 생성
    public static <T> ApiResponse<T> error(ErrorCode errorCode, T data) {
        return new ApiResponse<>(false, errorCode.getCode(), errorCode.getMessage(), data);
    }
}
