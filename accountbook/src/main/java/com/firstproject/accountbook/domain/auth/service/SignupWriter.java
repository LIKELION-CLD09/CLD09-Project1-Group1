/*
작성일: 2026-12-01
작성자: 최용건
설명: 회원과 기본 계좌를 하나의 트랜잭션으로 생성하여 저장한다.
*/
package com.firstproject.accountbook.domain.auth.service;

import com.firstproject.accountbook.domain.account.entity.Account;
import com.firstproject.accountbook.domain.account.repository.AccountRepository;
import com.firstproject.accountbook.domain.auth.dto.SignupRequest;
import com.firstproject.accountbook.domain.auth.dto.SignupResponse;
import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class SignupWriter {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    // 계좌 저장이 실패하면 회원 저장도 함께 롤백
    @Transactional
    public SignupResponse signup(SignupRequest request) {
        User user = userRepository.save(User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password())) // 원문 대신 BCrypt 해시 저장
                .name(request.name())
                .phoneNumber(request.phoneNumber())
                .build());
        accountRepository.save(Account.builder().user(user).build());
        return new SignupResponse(user.getId());
    }
}
