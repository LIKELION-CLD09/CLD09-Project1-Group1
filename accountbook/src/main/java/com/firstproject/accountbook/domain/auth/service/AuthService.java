/*
작성일: 2026-12-01
작성자: 최용건
설명: 회원가입 중복 검사와 로그인 인증을 수행하고 JWT 발급, 재발급 및 로그아웃을 관리한다.
*/
package com.firstproject.accountbook.domain.auth.service;

import com.firstproject.accountbook.domain.auth.dto.LoginRequest;
import com.firstproject.accountbook.domain.auth.dto.LoginResponse;
import com.firstproject.accountbook.domain.auth.dto.SignupRequest;
import com.firstproject.accountbook.domain.auth.dto.SignupResponse;
import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import com.firstproject.accountbook.global.exception.BusinessException;
import com.firstproject.accountbook.global.exception.ErrorCode;
import com.firstproject.accountbook.global.security.CustomUserDetails;
import com.firstproject.accountbook.global.security.JwtTokenProvider;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SignupWriter signupWriter;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    // 가입 전에 중복을 검사하고 회원과 기본 계좌 저장을 별도 트랜잭션에 위임
    public SignupResponse signup(SignupRequest request) {
        checkDuplicates(request);
        try {
            return signupWriter.signup(request);
        } catch (DataIntegrityViolationException e) {
            // 동시 가입으로 중복이 발생하면 트랜잭션 롤백 후 다시 확인하고, 다른 오류는 그대로 전파
            checkDuplicates(request);
            throw e;
        }
    }

    // 기존 이메일과 휴대폰 번호를 각각 검사하여 구분된 오류 코드 반환
    private void checkDuplicates(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new BusinessException(ErrorCode.DUPLICATE_PHONE_NUMBER);
        }
    }

    // 인증에 성공하면 토큰을 발급하고 리프레시 토큰을 회원 정보에 저장
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        } catch (BadCredentialsException | UsernameNotFoundException e) {
            // 존재하지 않는 이메일과 잘못된 비밀번호를 같은 오류로 처리
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findByIdForUpdate(principal.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));
        return issueTokens(user);
    }

    // 저장된 리프레시 토큰을 검증하고 두 토큰을 새로 발급
    @Transactional
    public LoginResponse refresh(String refreshToken) {
        return issueTokens(findUserByRefreshToken(refreshToken));
    }

    // 인증된 회원과 리프레시 토큰의 소유자가 일치할 때 토큰 삭제
    @Transactional
    public void logout(Long userId, String refreshToken) {
        User user = findUserByRefreshToken(refreshToken);
        if (!user.getId().equals(userId)) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        user.updateRefreshToken(null);
    }

    // 토큰 서명, 만료, 종류와 저장된 토큰의 일치 여부를 확인
    private User findUserByRefreshToken(String refreshToken) {
        Long userId;
        try {
            userId = jwtTokenProvider.getRefreshTokenUserId(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        if (userId == null) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        // 동시 재발급이나 로그아웃 시 토큰 확인과 갱신을 순서대로 처리
        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));
        if (!refreshToken.equals(user.getRefreshToken())) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        return user;
    }

    // 두 토큰을 발급하고 새 리프레시 토큰으로 기존 값을 교체
    private LoginResponse issueTokens(User user) {
        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId(), user.getEmail());
        user.updateRefreshToken(refreshToken);
        return new LoginResponse(accessToken, refreshToken);
    }
}
