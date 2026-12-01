/*
작성일: 2026-11-27
작성자: 최용건
설명: 회원(User) 엔티티 클래스.
      서비스 가입 사용자의 인증 정보(이메일, 암호화된 비밀번호, 리프레시 토큰)와
      기본 인적사항(이름, 휴대폰 번호)을 users 테이블에 매핑한다.
*/
package com.firstproject.accountbook.domain.user.entity;

import com.firstproject.accountbook.global.entity.BaseTimeEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Getter;
import jakarta.persistence.Column;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 기본 생성자 보호
@AllArgsConstructor
@Builder
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 회원 고유 ID (PK, Auto Increment)

    @Column(nullable = false, unique = true, length = 100)
    private String email; // 로그인용 이메일 (고유값)

    @Column(nullable = false)
    private String password; // BCrypt로 암호화된 비밀번호

    @Column(nullable = false, unique = true, length = 20)
    private String phoneNumber; // 휴대폰 번호 (고유값)

    @Column(nullable = false, length = 50)
    private String name; // 사용자 이름

    @Column(length = 500)
    private String refreshToken; // JWT 리프레시 토큰 저장 필드 (로그아웃 시 null 처리)

    // 로그인 또는 토큰 재발급 시 회원의 리프레시 토큰 갱신
    public void updateRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
