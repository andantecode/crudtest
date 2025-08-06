package com.example.practice.user.repository;

import com.example.practice.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@Import({JpaUserRepositoryImpl.class, com.example.practice.user.repository.jpa.UserEntityMapper.class})
@TestPropertySource(properties = {"repository.type=jpa"})
@DisplayName("JpaUserRepositoryImpl 테스트")
class JpaUserRepositoryImplTest {

    @Autowired
    private JpaUserRepositoryImpl userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("새로운 사용자 저장 - ID 자동 생성")
    void save_NewUser_GeneratesId() {
        // given
        User user = new User(null, "홍길동", "hong@example.com", 25);

        // when
        User savedUser = userRepository.save(user);

        // then
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getName()).isEqualTo("홍길동");
        assertThat(savedUser.getEmail()).isEqualTo("hong@example.com");
        assertThat(savedUser.getAge()).isEqualTo(25);
    }

    @Test
    @DisplayName("여러 사용자 저장 - ID 순차 증가")
    void save_MultipleUsers_SequentialIds() {
        // given
        User user1 = new User(null, "홍길동", "hong@example.com", 25);
        User user2 = new User(null, "김영희", "kim@example.com", 30);
        User user3 = new User(null, "이철수", "lee@example.com", 35);

        // when
        User savedUser1 = userRepository.save(user1);
        User savedUser2 = userRepository.save(user2);
        User savedUser3 = userRepository.save(user3);

        // then
        assertThat(savedUser1.getId()).isNotNull();
        assertThat(savedUser2.getId()).isNotNull();
        assertThat(savedUser3.getId()).isNotNull();
        assertThat(savedUser1.getId()).isLessThan(savedUser2.getId());
        assertThat(savedUser2.getId()).isLessThan(savedUser3.getId());
    }

    @Test
    @DisplayName("기존 사용자 업데이트")
    void save_ExistingUser_UpdatesData() {
        // given
        User user = new User(null, "홍길동", "hong@example.com", 25);
        User savedUser = userRepository.save(user);
        
        // 사용자 정보 수정
        User updatedUser = new User(savedUser.getId(), "홍길동 수정", "hong_updated@example.com", 26);

        // when
        User result = userRepository.save(updatedUser);

        // then
        assertThat(result.getId()).isEqualTo(savedUser.getId());
        assertThat(result.getName()).isEqualTo("홍길동 수정");
        assertThat(result.getEmail()).isEqualTo("hong_updated@example.com");
        assertThat(result.getAge()).isEqualTo(26);
    }

    @Test
    @DisplayName("나이가 null인 사용자 저장")
    void save_UserWithNullAge_Success() {
        // given
        User user = new User(null, "김영희", "kim@example.com", null);

        // when
        User savedUser = userRepository.save(user);

        // then
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getName()).isEqualTo("김영희");
        assertThat(savedUser.getEmail()).isEqualTo("kim@example.com");
        assertThat(savedUser.getAge()).isNull();
    }

    @Test
    @DisplayName("이메일 중복 검사 - 존재하는 경우")
    void existsByEmail_ExistingEmail_ReturnTrue() {
        // given
        User user = new User(null, "홍길동", "hong@example.com", 25);
        userRepository.save(user);

        // when
        boolean exists = userRepository.existsByEmail("hong@example.com");

        // then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("이메일 중복 검사 - 존재하지 않는 경우")
    void existsByEmail_NonExistingEmail_ReturnFalse() {
        // when
        boolean exists = userRepository.existsByEmail("notexist@example.com");

        // then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("이메일로 사용자 조회 - 존재하는 경우")
    void findByEmail_ExistingEmail_ReturnUser() {
        // given
        User user = new User(null, "홍길동", "hong@example.com", 25);
        User savedUser = userRepository.save(user);

        // when
        Optional<User> foundUser = userRepository.findByEmail("hong@example.com");

        // then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getId()).isEqualTo(savedUser.getId());
        assertThat(foundUser.get().getName()).isEqualTo("홍길동");
        assertThat(foundUser.get().getEmail()).isEqualTo("hong@example.com");
        assertThat(foundUser.get().getAge()).isEqualTo(25);
    }

    @Test
    @DisplayName("이름 검색 - 대소문자 구분 없이")
    void findByNameContaining_CaseInsensitive() {
        // given
        userRepository.save(new User(null, "홍길동", "hong1@example.com", 25));
        userRepository.save(new User(null, "김영희", "kim@example.com", 30));
        userRepository.save(new User(null, "이홍수", "lee@example.com", 35));

        // when
        List<User> result = userRepository.findByNameContaining("홍");

        // then
        assertThat(result).hasSize(2);
        assertThat(result).extracting("name").containsExactlyInAnyOrder("홍길동", "이홍수");
    }

    @Test
    @DisplayName("나이 범위로 사용자 조회")
    void findByAgeBetween_ReturnsUsersInRange() {
        // given
        userRepository.save(new User(null, "홍길동", "hong@example.com", 25));
        userRepository.save(new User(null, "김영희", "kim@example.com", 30));
        userRepository.save(new User(null, "이철수", "lee@example.com", 35));
        userRepository.save(new User(null, "박민수", "park@example.com", null)); // null 나이는 제외

        // when
        List<User> result = userRepository.findByAgeBetween(25, 30);

        // then
        assertThat(result).hasSize(2);
        assertThat(result).extracting("name").containsExactlyInAnyOrder("홍길동", "김영희");
    }

    @Test
    @DisplayName("사용자 수 조회")
    void count_ReturnsCorrectCount() {
        // given
        userRepository.save(new User(null, "홍길동", "hong@example.com", 25));
        userRepository.save(new User(null, "김영희", "kim@example.com", 30));

        // when
        long count = userRepository.count();

        // then
        assertThat(count).isEqualTo(2L);
    }

    @Test
    @DisplayName("사용자 삭제")
    void deleteById_RemovesUser() {
        // given
        User user = userRepository.save(new User(null, "홍길동", "hong@example.com", 25));

        // when
        userRepository.deleteById(user.getId());

        // then
        assertThat(userRepository.existsById(user.getId())).isFalse();
        assertThat(userRepository.count()).isEqualTo(0L);
    }

    @Test
    @DisplayName("모든 사용자 조회")
    void findAll_ReturnsAllUsers() {
        // given
        userRepository.save(new User(null, "홍길동", "hong@example.com", 25));
        userRepository.save(new User(null, "김영희", "kim@example.com", 30));
        userRepository.save(new User(null, "이철수", "lee@example.com", 35));

        // when
        List<User> allUsers = userRepository.findAll();

        // then
        assertThat(allUsers).hasSize(3);
        assertThat(allUsers).extracting("name")
            .containsExactlyInAnyOrder("홍길동", "김영희", "이철수");
    }
}
