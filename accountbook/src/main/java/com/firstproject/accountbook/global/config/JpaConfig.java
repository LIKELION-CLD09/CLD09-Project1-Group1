/*
작성일: 2026-11-27
작성자: 최용건
설명: JPA Auditing 기능을 활성화하는 설정 클래스.
      BaseTimeEntity를 상속받은 엔티티의 생성일시(createdAt)와 수정일시(updatedAt)를 자동으로 기록한다.
      @WebMvcTest 등 웹 슬라이스 테스트 시 JPA 빈 로딩 오류를 방지하기 위해 메인 클래스와 분리하여 구성한다.
*/
package com.firstproject.accountbook.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing // 엔티티 생성/수정 시간 자동 감시 활성화
public class JpaConfig {
}
