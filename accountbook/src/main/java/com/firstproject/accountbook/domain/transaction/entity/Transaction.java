/*
작성일: 2026-11-27
작성자: 최용건
설명: 거래 내역(Transaction) 엔티티 클래스.
      특정 계좌(Account)에 속한 수입(INCOME) 및 지출(EXPENSE) 내역(transactions 테이블)을 저장하며,
      금액, 거래 구분, 카테고리, 메모, 실제 거래 발생일을 관리한다.
*/
package com.firstproject.accountbook.domain.transaction.entity;

import com.firstproject.accountbook.domain.account.entity.Account;
import com.firstproject.accountbook.global.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import java.time.LocalDate;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 기본 생성자 보호
@AllArgsConstructor
@Builder
public class Transaction extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 거래 내역 고유 ID (PK, Auto Increment)

    @ManyToOne(fetch = FetchType.LAZY) // 지연 로딩으로 계좌 엔티티 필요 시 조회
    @JoinColumn(name = "account_id", nullable = false)
    private Account account; // 거래가 속한 계좌 (accounts.id 외래키)

    @Column(nullable = false)
    private Long amount; // 거래 금액

    @Column(nullable = false, length = 20)
    private String type; // 거래 구분 (INCOME: 수입, EXPENSE: 지출)

    @Column(nullable = false, length = 20)
    private String category; // 거래 카테고리 (예: 식비, 교통, 급여 등)

    @Column(length = 255)
    private String description; // 거래 상세 메모/설명

    @Column(nullable = false)
    private String transactionDate; // 실제 거래 발생 일자

    public void update(Long amount, String type, String category,
                       String description, String transactionDate) {
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.transactionDate = transactionDate;
    }
}
