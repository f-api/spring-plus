package org.example.expert.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration                  // 스프링 설정 클래스 표시
@RequiredArgsConstructor        // final 필드(EntityManager) 주입을 위한 생성자 자동 생성
public class QueryDSLConfig {

    @PersistenceContext         // JPA 표준 방식으로 영속성 컨텍스트(EntityManager) 주입
    private final EntityManager entityManager;

    @Bean                       // JPAQueryFactory를 스프링 빈으로 등록하여 재사용
    public JPAQueryFactory jpaQueryFactory() {

        // 스레드 세이프: 내부적으로 EntityManager를 위임 받아 쿼리를 생성
        return new JPAQueryFactory(entityManager);
    }
}
