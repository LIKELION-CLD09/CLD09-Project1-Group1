/*
작성일: 2026-12-01
작성자: 최용건
설명: 격리된 H2 데이터베이스에서 회원가입과 로그인 데이터의 저장 및 트랜잭션 롤백을 확인한다.
*/
package com.firstproject.accountbook.domain.auth.service;

import com.firstproject.accountbook.domain.account.entity.Account;
import com.firstproject.accountbook.domain.account.repository.AccountRepository;
import com.firstproject.accountbook.domain.auth.dto.LoginRequest;
import com.firstproject.accountbook.domain.auth.dto.LoginResponse;
import com.firstproject.accountbook.domain.auth.dto.SignupRequest;
import com.firstproject.accountbook.domain.auth.dto.SignupResponse;
import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

// 실제 개발 데이터베이스 대신 테스트 전용 인메모리 데이터베이스 사용
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.secret=test-jwt-secret-key-for-accountbook-project-256bit-minimum"
})
class AuthPersistenceTest {

    @Autowired private AuthService authService;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @MockitoSpyBean private AccountRepository accountRepository;

    // 회원, 기본 계좌와 로그인 리프레시 토큰이 저장되는지 확인
    @Test
    void signupAndLoginPersistUserAccountAndRefreshToken() {
        SignupResponse signup = authService.signup(
                new SignupRequest("persist@example.com", "password123", "Tester", "01011112222"));
        User user = userRepository.findById(signup.userId()).orElseThrow();
        assertThat(passwordEncoder.matches("password123", user.getPassword())).isTrue();
        assertThat(accountRepository.findAll())
                .anySatisfy(account -> assertThat(account.getUser().getId()).isEqualTo(user.getId()));

        LoginResponse login = authService.login(new LoginRequest("persist@example.com", "password123"));
        assertThat(userRepository.findById(user.getId()).orElseThrow().getRefreshToken())
                .isEqualTo(login.refreshToken());
    }

    // 계좌 저장 실패 시 같은 트랜잭션의 회원 저장도 롤백되는지 확인
    @Test
    void accountFailureRollsBackUserCreation() {
        doThrow(new DataIntegrityViolationException("account failure"))
                .when(accountRepository).save(any(Account.class));
        SignupRequest request = new SignupRequest("rollback@example.com", "password123", "Tester", "01033334444");

        assertThatThrownBy(() -> authService.signup(request))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(userRepository.existsByEmail(request.email())).isFalse();
    }
}
