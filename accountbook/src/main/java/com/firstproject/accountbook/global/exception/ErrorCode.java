/*
작성일: 2026-11-27
작성자: 최용건
설명: 애플리케이션 전역에서 발생하는 예외의 HTTP 상태 코드, 커스텀 에러 코드, 기본 메시지를 중앙 관리하는 열거형.
      도메인별(공통, 인증/보안, 회원, 계좌, 거래내역)로 에러 코드를 체계화하여 클라이언트와 일관된 에러 규격을 유지한다.
*/
package com.firstproject.accountbook.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통 예외 (C001 ~ C006)
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "C001", "잘못된 입력값입니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "C002", "지원하지 않는 HTTP 메서드입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C003", "서버 내부 오류가 발생했습니다."),
    INVALID_TYPE_VALUE(HttpStatus.BAD_REQUEST, "C004", "잘못된 타입의 요청입니다."),
    MISSING_REQUEST_PARAMETER(HttpStatus.BAD_REQUEST, "C005", "필수 요청 파라미터가 누락되었습니다."),
    JSON_PARSE_ERROR(HttpStatus.BAD_REQUEST, "C006", "요청 본문을 읽을 수 없습니다."),

    // 인증 / 보안 예외 (A001 ~ A006)
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "A001", "인증이 필요합니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "A002", "접근 권한이 없습니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "A003", "유효하지 않은 토큰입니다."),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "A004", "만료된 토큰입니다."),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "A005", "유효하지 않은 리프레시 토큰입니다."),
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "A006", "로그인에 실패했습니다."),

    // 회원 도메인 예외 (U001 ~ U004)
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "U001", "사용자를 찾을 수 없습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "U002", "이미 사용 중인 이메일입니다."),
    DUPLICATE_PHONE_NUMBER(HttpStatus.CONFLICT, "U003", "이미 사용 중인 휴대폰 번호입니다."),
    PASSWORD_MISMATCH(HttpStatus.BAD_REQUEST, "U004", "비밀번호가 일치하지 않습니다."),

    // 계좌 도메인 예외 (AC001 ~ AC002)
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "AC001", "계좌를 찾을 수 없습니다."),
    ACCOUNT_ACCESS_DENIED(HttpStatus.FORBIDDEN, "AC002", "해당 계좌에 대한 접근 권한이 없습니다."),

    // 거래 내역 도메인 예외 (T001 ~ T003)
    TRANSACTION_NOT_FOUND(HttpStatus.NOT_FOUND, "T001", "거래 내역을 찾을 수 없습니다."),
    TRANSACTION_ACCESS_DENIED(HttpStatus.FORBIDDEN, "T002", "해당 거래 내역에 대한 접근 권한이 없습니다."),
    INVALID_TRANSACTION_TYPE(HttpStatus.BAD_REQUEST, "T003", "올바르지 않은 거래 구분입니다.");

    private final HttpStatus status; // HTTP 응답 상태 코드
    private final String code;       // 프론트엔드 분기 처리를 위한 커스텀 에러 코드
    private final String message;    // 기본 에러 메시지
}
