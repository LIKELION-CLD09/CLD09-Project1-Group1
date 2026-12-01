/*
작성일: 2026-11-27
작성자: 최용건
설명: 유저(User) 엔티티의 데이터베이스 접근을 담당하는 Spring Data JPA 리포지토리 인터페이스.
      회원가입 시 중복 검사(이메일, 휴대폰 번호) 및 로그인/인증 시 회원 조회 기능을 제공한다.
*/
package com.firstproject.accountbook.domain.user.repository;

import com.firstproject.accountbook.domain.user.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // 이메일을 기준으로 회원 정보를 조회 (로그인 및 JWT 인증 시 사용)
    Optional<User> findByEmail(String email);

    // 토큰 갱신 작업이 동시에 진행되지 않도록 회원 행에 쓰기 잠금을 적용
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);

    // 동일한 이메일이 이미 존재하는지 여부 확인 (회원가입 중복 검증)
    boolean existsByEmail(String email);

    // 동일한 휴대폰 번호가 이미 존재하는지 여부 확인 (회원가입 중복 검증)
    boolean existsByPhoneNumber(String phoneNumber);
}
