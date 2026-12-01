/*
작성일: 2026-11-27
작성자: 최용건
설명: Spring Security의 UserDetails 인터페이스를 구현한 인증 사용자 정보 클래스.
      User 엔티티의 식별자(userId), 이메일, 비밀번호, 이름 및 기본 권한(ROLE_USER)을 보관하며
      컨트롤러에서 @AuthenticationPrincipal을 통해 현재 로그인한 회원 정보를 조회할 때 사용된다.
*/
package com.firstproject.accountbook.global.security;

import com.firstproject.accountbook.domain.user.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Long userId;                                  // 회원 고유 ID (users.id)
    private final String email;                                 // 로그인 이메일
    private final String password;                              // 암호화된 비밀번호
    private final String name;                                  // 사용자 이름
    private final Collection<? extends GrantedAuthority> authorities; // 부여된 권한 목록

    // User 엔티티로부터 인증 객체 생성
    public CustomUserDetails(User user) {
        this.userId = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.name = user.getName();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    // Spring Security 기본 식별자(username)로 이메일 사용
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 계정 만료 여부 미사용
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // 계정 잠금 여부 미사용
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 비밀번호 만료 여부 미사용
    }

    @Override
    public boolean isEnabled() {
        return true; // 계정 활성화 여부
    }
}
