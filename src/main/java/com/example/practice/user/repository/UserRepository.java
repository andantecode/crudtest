package com.example.practice.user.repository;

import com.example.practice.user.User;

import java.util.List;
import java.util.Optional;

/**
 * 사용자 데이터 접근을 위한 Repository 인터페이스
 */
public interface UserRepository {

    /**
     * 사용자를 저장합니다.
     */
    User save(User user);

    /**
     * ID로 사용자를 조회합니다.
     */
    Optional<User> findById(Long id);

    /**
     * 모든 사용자를 조회합니다.
     */
    List<User> findAll();

    /**
     * 사용자를 삭제합니다.
     */
    void deleteById(Long id);

    /**
     * 사용자 존재 여부를 확인합니다.
     */
    boolean existsById(Long id);

    /**
     * 이메일로 사용자 존재 여부를 확인합니다.
     */
    boolean existsByEmail(String email);

    /**
     * 이메일로 사용자를 조회합니다.
     */
    Optional<User> findByEmail(String email);

    /**
     * 이름에 특정 문자열이 포함된 사용자들을 조회합니다.
     */
    List<User> findByNameContaining(String name);

    /**
     * 나이 범위로 사용자들을 조회합니다.
     */
    List<User> findByAgeBetween(Integer minAge, Integer maxAge);

    /**
     * 전체 사용자 수를 조회합니다.
     */
    long count();

    /**
     * 모든 사용자를 삭제합니다.
     */
    void deleteAll();
}
