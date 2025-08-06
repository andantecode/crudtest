package com.example.practice.user.repository;

import com.example.practice.user.User;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-Memory 방식의 UserRepository 구현체
 */
@Component("userRepositoryMemoryImpl")
@ConditionalOnProperty(name = "repository.type", havingValue = "memory")
public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            // 새로운 사용자 생성
            user.setId(idGenerator.getAndIncrement());
        }
        users.put(user.getId(), copyUser(user));
        return copyUser(user);
    }

    @Override
    public Optional<User> findById(Long id) {
        User user = users.get(id);
        return user != null ? Optional.of(copyUser(user)) : Optional.empty();
    }

    @Override
    public List<User> findAll() {
        return users.values().stream()
                .map(this::copyUser)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        users.remove(id);
    }

    @Override
    public boolean existsById(Long id) {
        return users.containsKey(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return users.values().stream()
                .anyMatch(user -> user.getEmail().equals(email));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return users.values().stream()
                .filter(user -> user.getEmail().equals(email))
                .findFirst()
                .map(this::copyUser);
    }

    @Override
    public List<User> findByNameContaining(String name) {
        return users.values().stream()
                .filter(user -> user.getName().toLowerCase().contains(name.toLowerCase()))
                .map(this::copyUser)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findByAgeBetween(Integer minAge, Integer maxAge) {
        return users.values().stream()
                .filter(user -> user.getAge() != null)
                .filter(user -> user.getAge() >= minAge && user.getAge() <= maxAge)
                .map(this::copyUser)
                .collect(Collectors.toList());
    }

    @Override
    public long count() {
        return users.size();
    }

    @Override
    public void deleteAll() {
        users.clear();
        idGenerator.set(1);
    }

    /**
     * 사용자 객체를 복사합니다. (불변성 보장)
     */
    private User copyUser(User user) {
        return new User(user.getId(), user.getName(), user.getEmail(), user.getAge());
    }
}
