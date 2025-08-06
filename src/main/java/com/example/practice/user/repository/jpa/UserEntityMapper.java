package com.example.practice.user.repository.jpa;

import com.example.practice.user.User;
import org.springframework.stereotype.Component;

/**
 * User 도메인 객체와 UserEntity 간의 매핑을 담당하는 Mapper
 */
@Component
public class UserEntityMapper {

    /**
     * User 도메인 객체를 UserEntity로 변환
     */
    public UserEntity toEntity(User user) {
        if (user == null) {
            return null;
        }
        return new UserEntity(user.getId(), user.getName(), user.getEmail(), user.getAge());
    }

    /**
     * UserEntity를 User 도메인 객체로 변환
     */
    public User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        return new User(entity.getId(), entity.getName(), entity.getEmail(), entity.getAge());
    }

    /**
     * 새로운 User 생성을 위한 Entity 변환 (ID 없이)
     */
    public UserEntity toNewEntity(User user) {
        if (user == null) {
            return null;
        }
        return new UserEntity(user.getName(), user.getEmail(), user.getAge());
    }

    /**
     * 기존 Entity에 User 정보 업데이트
     */
    public void updateEntity(UserEntity entity, User user) {
        if (entity == null || user == null) {
            return;
        }
        entity.setName(user.getName());
        entity.setEmail(user.getEmail());
        entity.setAge(user.getAge());
    }
}
