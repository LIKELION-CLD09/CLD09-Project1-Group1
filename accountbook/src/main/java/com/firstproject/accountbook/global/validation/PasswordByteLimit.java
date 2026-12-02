/*
작성일: 2026-12-01
작성자: 최용건
설명: BCrypt의 입력 제한에 맞춰 비밀번호의 UTF-8 바이트 길이와 최소 문자 수를 검증한다.
*/
package com.firstproject.accountbook.global.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

// 요청 DTO의 필드, 매개변수, record 구성 요소에서 사용할 수 있는 검증 애너테이션
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordByteLimit.Validator.class)
public @interface PasswordByteLimit {
    String message() default "비밀번호 길이가 올바르지 않습니다.";
    int minCharacters() default 0; // 가입 시 최소 문자 수를 지정하고 로그인 시에는 적용하지 않음
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<PasswordByteLimit, String> {
        private int minCharacters;

        // 애너테이션에 지정된 최소 문자 수를 검증기에 전달
        @Override
        public void initialize(PasswordByteLimit constraint) {
            minCharacters = constraint.minCharacters();
        }

        // null 검사는 @NotBlank에 맡기고 유니코드 코드 포인트 수와 UTF-8 바이트 수를 검증
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            return value == null || (value.codePointCount(0, value.length()) >= minCharacters
                    && value.getBytes(StandardCharsets.UTF_8).length <= 72);
        }
    }
}
