/*
작성일: 2026-11-27
작성자: 최용건
설명: 계좌(자산) 엔티티 클래스.
      회원(User)이 보유한 계좌(accounts 테이블)를 나타내며, User와 다대일(N:1) 연관관계를 맺는다.
      BaseTimeEntity를 상속받아 생성일시와 수정일시를 자동으로 관리한다.
*/
package com.firstproject.accountbook.domain.account.entity;

import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.global.entity.BaseTimeEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 스펙상 기본 생성자 필요, 외부 직접 생성은 제한
@AllArgsConstructor
@Builder
public class Account extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 계좌 고유 ID (PK, Auto Increment)

    @ManyToOne(fetch = FetchType.LAZY) // 지연 로딩으로 불필요한 회원 조인 방지
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // 계좌 소유 회원 (users.id 외래키)
}
