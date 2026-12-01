/*
작성일: 2026-12-01
작성자: 최용건
설명: 계좌 엔티티의 저장 및 조회를 담당하는 Spring Data JPA 리포지토리.
*/
package com.firstproject.accountbook.domain.account.repository;

import com.firstproject.accountbook.domain.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
