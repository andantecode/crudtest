package com.example.practice.user.business;

import com.example.practice.common.Business;
import com.example.practice.user.User;
import com.example.practice.user.service.UserService;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Business
@RequiredArgsConstructor
public class UserBusiness {

    private final UserService userService;

    /**
     * 사용자를 생성합니다.
     * 비즈니스 로직: 이메일 중복 검증 후 사용자 생성
     */
    public User createUser(String name, String email, Integer age) {
        // 비즈니스 룰: 이메일 중복 검사
        if (userService.existsByEmail(email)) {
            throw new IllegalArgumentException("이미 존재하는 이메일입니다: " + email);
        }

        // 사용자 생성
        return userService.createUser(name, email, age);
    }

    /**
     * 사용자를 조회합니다.
     */
    public User getUser(Long id) {
        return userService.getUserById(id);
    }

    /**
     * 모든 사용자를 조회합니다.
     */
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    /**
     * 사용자 정보를 수정합니다.
     * 비즈니스 로직: 이메일 변경 시 중복 검증
     */
    public User updateUser(Long id, String name, String email, Integer age) {
        // 기존 사용자 존재 여부 확인
        User existingUser = userService.getUserById(id);

        // 비즈니스 룰: 이메일이 변경되는 경우 중복 검사
        if (email != null && !email.equals(existingUser.getEmail())) {
            if (userService.existsByEmail(email)) {
                throw new IllegalArgumentException("이미 존재하는 이메일입니다: " + email);
            }
        }

        // 사용자 정보 수정
        return userService.updateUser(id, name, email, age);
    }

    /**
     * 사용자를 삭제합니다.
     * 비즈니스 로직: 사용자 존재 여부 확인 후 삭제
     */
    public void deleteUser(Long id) {
        // 사용자 존재 여부 확인
        userService.getUserById(id);
        
        // 사용자 삭제
        userService.deleteUser(id);
    }
}
