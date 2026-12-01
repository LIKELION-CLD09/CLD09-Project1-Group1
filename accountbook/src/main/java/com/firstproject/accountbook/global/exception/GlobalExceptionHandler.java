/*
작성일: 2026-11-27
작성자: 최용건
수정일: 2026-12-01
설명: 컨트롤러 전역에서 발생하는 예외를 가로채 일관된 ApiResponse 형식으로 변환하는 @RestControllerAdvice 핸들러.
      비즈니스 예외(BusinessException), 요청 데이터 유효성 검증 예외(@Valid), 파라미터/JSON 파싱 예외,
      보안 예외 및 예상치 못한 서버 내부 예외를 모두 일관된 규격으로 처리하며 비밀번호는 노출하지 않는다.
*/
package com.firstproject.accountbook.global.exception;

import com.firstproject.accountbook.global.common.ApiResponse;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 비즈니스 로직 수행 중 명시적으로 던진 BusinessException 처리
    @ExceptionHandler(BusinessException.class)
    protected ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        log.warn("BusinessException: code={}, message={}", errorCode.getCode(), e.getMessage());
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.error(errorCode, e.getMessage()));
    }

    // @RequestBody + @Valid 검증 실패 시 필드별 오류 상세 목록 반환
    @ExceptionHandler(MethodArgumentNotValidException.class)
    protected ResponseEntity<ApiResponse<List<FieldErrorDetail>>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e) {
        log.warn("MethodArgumentNotValidException: request validation failed"); // 입력값이 로그에 노출되지 않도록 제외
        List<FieldErrorDetail> errors = extractFieldErrors(e.getBindingResult());
        return ResponseEntity
                .status(ErrorCode.INVALID_INPUT_VALUE.getStatus())
                .body(ApiResponse.error(ErrorCode.INVALID_INPUT_VALUE, errors));
    }

    // @ModelAttribute / 쿼리 파라미터 바인딩 검증 실패 처리
    @ExceptionHandler(BindException.class)
    protected ResponseEntity<ApiResponse<List<FieldErrorDetail>>> handleBindException(BindException e) {
        log.warn("BindException: request validation failed"); // 입력값이 로그에 노출되지 않도록 제외
        List<FieldErrorDetail> errors = extractFieldErrors(e.getBindingResult());
        return ResponseEntity
                .status(ErrorCode.INVALID_INPUT_VALUE.getStatus())
                .body(ApiResponse.error(ErrorCode.INVALID_INPUT_VALUE, errors));
    }

    // 필수 @RequestParam 누락 시 처리
    @ExceptionHandler(MissingServletRequestParameterException.class)
    protected ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException e) {
        log.warn("MissingServletRequestParameterException: {}", e.getMessage());
        return ResponseEntity
                .status(ErrorCode.MISSING_REQUEST_PARAMETER.getStatus())
                .body(ApiResponse.error(ErrorCode.MISSING_REQUEST_PARAMETER));
    }

    // 요청 파라미터 타입 변환 실패 시 처리 (예: 숫자 자리에 문자열 전달)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    protected ResponseEntity<ApiResponse<Void>> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException e) {
        log.warn("MethodArgumentTypeMismatchException: {}", e.getMessage());
        return ResponseEntity
                .status(ErrorCode.INVALID_TYPE_VALUE.getStatus())
                .body(ApiResponse.error(ErrorCode.INVALID_TYPE_VALUE));
    }

    // 잘못된 JSON 문법이나 역직렬화 불가 요청 본문 처리
    @ExceptionHandler(HttpMessageNotReadableException.class)
    protected ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e) {
        log.warn("HttpMessageNotReadableException: {}", e.getMessage());
        return ResponseEntity
                .status(ErrorCode.JSON_PARSE_ERROR.getStatus())
                .body(ApiResponse.error(ErrorCode.JSON_PARSE_ERROR));
    }

    // 엔드포인트가 지원하지 않는 HTTP 메서드 요청 시 405 반환
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    protected ResponseEntity<ApiResponse<Void>> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException e) {
        log.warn("HttpRequestMethodNotSupportedException: {}", e.getMessage());
        return ResponseEntity
                .status(ErrorCode.METHOD_NOT_ALLOWED.getStatus())
                .body(ApiResponse.error(ErrorCode.METHOD_NOT_ALLOWED));
    }

    // 컨트롤러/메서드 레벨 인가 실패(403) 처리
    @ExceptionHandler(AccessDeniedException.class)
    protected ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("AccessDeniedException: {}", e.getMessage());
        return ResponseEntity
                .status(ErrorCode.ACCESS_DENIED.getStatus())
                .body(ApiResponse.error(ErrorCode.ACCESS_DENIED));
    }

    // 컨트롤러/서비스 레벨 인증 실패(401) 처리
    @ExceptionHandler(AuthenticationException.class)
    protected ResponseEntity<ApiResponse<Void>> handleAuthenticationException(AuthenticationException e) {
        log.warn("AuthenticationException: {}", e.getMessage());
        return ResponseEntity
                .status(ErrorCode.UNAUTHORIZED.getStatus())
                .body(ApiResponse.error(ErrorCode.UNAUTHORIZED));
    }

    // 위에서 처리되지 않은 모든 예외는 500 Internal Server Error로 안전하게 반환
    @ExceptionHandler(Exception.class)
    protected ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
        log.error("Unhandled Exception", e);
        return ResponseEntity
                .status(ErrorCode.INTERNAL_SERVER_ERROR.getStatus())
                .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR));
    }

    // 필드명, 거부된 값, 오류 사유를 추출하되 비밀번호와 토큰 필드의 값은 제외
    private List<FieldErrorDetail> extractFieldErrors(BindingResult bindingResult) {
        return bindingResult.getFieldErrors().stream()
                .map(error -> new FieldErrorDetail(
                        error.getField(),
                        error.getField().toLowerCase(java.util.Locale.ROOT).contains("password")
                                || error.getField().toLowerCase(java.util.Locale.ROOT).contains("token")
                                || error.getRejectedValue() == null ? "" : error.getRejectedValue().toString(),
                        error.getDefaultMessage()
                ))
                .toList();
    }

    // 유효성 검증 실패 필드 상세 정보 DTO
    @Getter
    public static class FieldErrorDetail {
        private final String field;  // 오류가 발생한 요청 필드명
        private final String value;  // 클라이언트가 전달한 잘못된 값
        private final String reason; // 검증 실패 사유 메시지

        public FieldErrorDetail(String field, String value, String reason) {
            this.field = field;
            this.value = value;
            this.reason = reason;
        }
    }
}
