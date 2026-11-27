/*
작성일: 2026-11-27
작성자: 최용건
설명: 모든 JPA 엔티티의 생성일시(createdAt)와 수정일시(updatedAt)를 자동으로 관리하는 공통 추상 클래스.
      @MappedSuperclass와 AuditingEntityListener를 통해 하위 엔티티 테이블에 날짜 컬럼을 상속한다.
*/
package com.firstproject.accountbook.global.entity;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Column;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@MappedSuperclass // 테이블로 매핑되지 않고 자식 엔티티에 컬럼 정보만 상속
@EntityListeners(AuditingEntityListener.class) // 엔티티 영속/수정 이벤트 시 시간 자동 주입
public abstract class BaseTimeEntity {

    @CreatedDate
    @Column(updatable = false) // 최초 생성 후 수정 시에는 변경되지 않도록 고정
    private LocalDateTime createdAt; // 엔티티 생성 일시

    @LastModifiedDate
    private LocalDateTime updatedAt; // 엔티티 최종 수정 일시
}