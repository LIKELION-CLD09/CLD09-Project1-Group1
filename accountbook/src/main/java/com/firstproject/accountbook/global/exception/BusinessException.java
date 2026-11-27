/*
작성일: 2026-11-27
작성자: 최용건
설명: 서비스 계층에서 비즈니스 규칙 위반 시 발생시키는 커스텀 런타임 예외 클래스.
      ErrorCode를 필드로 보유하여 GlobalExceptionHandler가 적절한 HTTP 상태와 공통 응답으로 변환할 수 있게 한다.
*/
package com.firstproject.accountbook.global.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode; // 발생한 예외에 대응하는 에러 코드

    // ErrorCode의 기본 메시지를 사용하는 생성자
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    // 상황에 맞는 상세 메시지를 직접 지정하는 생성자
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
