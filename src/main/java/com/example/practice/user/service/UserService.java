package com.example.practice.user.service;

import com.example.practice.user.User;
import com.example.practice.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * 새로운 사용자를 생성합니다.
     */
    public User createUser(String name, String email, Integer age) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        
        return userRepository.save(user);
    }

    /**
     * ID로 사용자를 조회합니다.
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. ID: " + id));
    }

    /**
     * 모든 사용자를 조회합니다.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * 사용자 정보를 수정합니다.
     */
    public User updateUser(Long id, String name, String email, Integer age) {
        User user = getUserById(id);
        
        // null이 아닌 값만 업데이트 (부분 업데이트 지원)
        if (name != null) {
            user.setName(name);
        }
        if (email != null) {
            user.setEmail(email);
        }
        if (age != null) {
            user.setAge(age);
        }
        
        return userRepository.save(user);
    }

    /**
     * 사용자를 삭제합니다.
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("삭제할 사용자를 찾을 수 없습니다. ID: " + id);
        }
        userRepository.deleteById(id);
    }

    /**
     * 이메일로 사용자 존재 여부를 확인합니다.
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * 이메일로 사용자를 조회합니다.
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("해당 이메일의 사용자를 찾을 수 없습니다: " + email));
    }

    /**
     * 이름으로 사용자들을 조회합니다.
     */
    public List<User> getUsersByName(String name) {
        return userRepository.findByNameContaining(name);
    }

    /**
     * 나이 범위로 사용자들을 조회합니다.
     */
    public List<User> getUsersByAgeRange(Integer minAge, Integer maxAge) {
        return userRepository.findByAgeBetween(minAge, maxAge);
    }

    /**
     * 전체 사용자 수를 조회합니다.
     */
    public long getTotalUserCount() {
        return userRepository.count();
    }
}
