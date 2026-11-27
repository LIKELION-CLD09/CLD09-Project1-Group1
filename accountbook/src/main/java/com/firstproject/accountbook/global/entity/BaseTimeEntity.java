/*
작성일: 2026-11-27
작성자: 최용건
설명: 생성일시 및 수정일시를 자동으로 관리하는 엔티티 클래스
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
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}