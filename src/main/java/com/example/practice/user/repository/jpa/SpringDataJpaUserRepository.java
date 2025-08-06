package com.example.practice.user.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository 인터페이스
 */
public interface SpringDataJpaUserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * 이메일로 사용자 존재 여부 확인
     */
    boolean existsByEmail(String email);

    /**
     * 이메일로 사용자 조회
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * 이름에 특정 문자열이 포함된 사용자들을 조회
     */
    List<UserEntity> findByNameContainingIgnoreCase(String name);

    /**
     * 나이 범위로 사용자들을 조회
     */
    List<UserEntity> findByAgeBetween(Integer minAge, Integer maxAge);

    /**
     * 나이가 null이 아닌 사용자들을 나이 범위로 조회
     */
    @Query("SELECT u FROM UserEntity u WHERE u.age IS NOT NULL AND u.age BETWEEN :minAge AND :maxAge")
    List<UserEntity> findByAgeBetweenAndAgeIsNotNull(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge);
}
