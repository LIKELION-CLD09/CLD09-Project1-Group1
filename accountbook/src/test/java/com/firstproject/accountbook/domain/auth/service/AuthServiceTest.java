/*
작성일: 2026-12-01
작성자: 최용건
설명: 회원가입 중 동시 요청으로 중복이 발생했을 때의 서비스 예외 처리를 확인한다.
*/
package com.firstproject.accountbook.domain.auth.service;

import com.firstproject.accountbook.domain.auth.dto.SignupRequest;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import com.firstproject.accountbook.global.exception.BusinessException;
import com.firstproject.accountbook.global.exception.ErrorCode;
import com.firstproject.accountbook.global.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    // 가입 트랜잭션 실패 후 재검사한 이메일 중복을 기존 비즈니스 오류로 변환하는지 확인
    @Test
    void concurrentDuplicateIsReportedAfterRollback() {
        UserRepository users = mock(UserRepository.class);
        SignupWriter writer = mock(SignupWriter.class);
        AuthService service = new AuthService(users, writer, mock(AuthenticationManager.class),
                mock(JwtTokenProvider.class));
        SignupRequest request = new SignupRequest("user@example.com", "password123", "Tester", "01012345678");
        when(users.existsByEmail(request.email())).thenReturn(false, true);
        when(writer.signup(request)).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> service.signup(request))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DUPLICATE_EMAIL));
    }
}
