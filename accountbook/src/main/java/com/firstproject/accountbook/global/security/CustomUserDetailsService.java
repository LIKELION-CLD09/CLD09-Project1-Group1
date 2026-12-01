/*
작성일: 2026-11-27
작성자: 최용건
설명: Spring Security의 UserDetailsService 구현 클래스.
      로그인 요청 및 JWT 토큰 인증 과정에서 이메일을 기반으로 DB에서 회원 정보를 조회해
      CustomUserDetails 객체로 반환한다.
*/
package com.firstproject.accountbook.global.security;

import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository; // 회원 정보 조회용 리포지토리

    // 이메일(username)로 회원을 조회하여 Spring Security 인증 객체(CustomUserDetails)로 변환
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + email));
        return new CustomUserDetails(user);
    }
}
