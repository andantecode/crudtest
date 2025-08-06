package com.example.practice.config;

import org.springframework.context.annotation.Configuration;

/**
 * Repository 구현체 설정 클래스
 * 
 * Repository 구현체들은 각각의 클래스에서 @ConditionalOnProperty로 직접 관리됩니다.
 * - InMemoryUserRepository: repository.type=memory
 * - JpaUserRepositoryImpl: repository.type=jpa (기본값)
 */
@Configuration
public class RepositoryConfig {
    // 빈 설정 클래스 - 실제 Bean 등록은 각 구현체에서 수행
}
