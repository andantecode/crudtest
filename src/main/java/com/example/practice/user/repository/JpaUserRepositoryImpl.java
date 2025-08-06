package com.example.practice.user.repository;

import com.example.practice.user.User;
import com.example.practice.user.repository.jpa.SpringDataJpaUserRepository;
import com.example.practice.user.repository.jpa.UserEntity;
import com.example.practice.user.repository.jpa.UserEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * JPA 기반 UserRepository 구현체
 */
@Component("userRepositoryJpaImpl")
@ConditionalOnProperty(name = "repository.type", havingValue = "jpa", matchIfMissing = true)
@RequiredArgsConstructor
public class JpaUserRepositoryImpl implements UserRepository {

    private final SpringDataJpaUserRepository springDataJpaUserRepository;
    private final UserEntityMapper userEntityMapper;

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            // 새로운 사용자 생성
            UserEntity entity = userEntityMapper.toNewEntity(user);
            UserEntity savedEntity = springDataJpaUserRepository.save(entity);
            return userEntityMapper.toDomain(savedEntity);
        } else {
            // 기존 사용자 업데이트
            UserEntity entity = springDataJpaUserRepository.findById(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. ID: " + user.getId()));
            userEntityMapper.updateEntity(entity, user);
            UserEntity savedEntity = springDataJpaUserRepository.save(entity);
            return userEntityMapper.toDomain(savedEntity);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        return springDataJpaUserRepository.findById(id)
                .map(userEntityMapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return springDataJpaUserRepository.findAll().stream()
                .map(userEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        springDataJpaUserRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return springDataJpaUserRepository.existsById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return springDataJpaUserRepository.existsByEmail(email);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return springDataJpaUserRepository.findByEmail(email)
                .map(userEntityMapper::toDomain);
    }

    @Override
    public List<User> findByNameContaining(String name) {
        return springDataJpaUserRepository.findByNameContainingIgnoreCase(name).stream()
                .map(userEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findByAgeBetween(Integer minAge, Integer maxAge) {
        return springDataJpaUserRepository.findByAgeBetweenAndAgeIsNotNull(minAge, maxAge).stream()
                .map(userEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long count() {
        return springDataJpaUserRepository.count();
    }

    @Override
    public void deleteAll() {
        springDataJpaUserRepository.deleteAll();
    }
}
