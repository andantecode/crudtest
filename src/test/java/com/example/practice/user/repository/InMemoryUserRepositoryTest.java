package com.example.practice.user.repository;

import com.example.practice.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DisplayName("InMemoryUserRepository Create 테스트")
class InMemoryUserRepositoryTest {

    private InMemoryUserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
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
        assertThat(savedUser.getId()).isEqualTo(1L);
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
        assertThat(savedUser1.getId()).isEqualTo(1L);
        assertThat(savedUser2.getId()).isEqualTo(2L);
        assertThat(savedUser3.getId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("기존 사용자 업데이트 - ID 유지")
    void save_ExistingUser_KeepsId() {
        // given
        User user = new User(null, "홍길동", "hong@example.com", 25);
        User savedUser = userRepository.save(user);
        
        // 기존 사용자 정보 수정
        savedUser.setName("홍길동 수정");
        savedUser.setAge(26);

        // when
        User updatedUser = userRepository.save(savedUser);

        // then
        assertThat(updatedUser.getId()).isEqualTo(savedUser.getId());
        assertThat(updatedUser.getName()).isEqualTo("홍길동 수정");
        assertThat(updatedUser.getAge()).isEqualTo(26);
        
        // Repository에서 조회해도 동일한 정보
        Optional<User> foundUser = userRepository.findById(savedUser.getId());
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo("홍길동 수정");
        assertThat(foundUser.get().getAge()).isEqualTo(26);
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
        // given
        User user = new User(null, "홍길동", "hong@example.com", 25);
        userRepository.save(user);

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
    @DisplayName("이메일로 사용자 조회 - 존재하지 않는 경우")
    void findByEmail_NonExistingEmail_ReturnEmpty() {
        // when
        Optional<User> foundUser = userRepository.findByEmail("notexist@example.com");

        // then
        assertThat(foundUser).isEmpty();
    }

    @Test
    @DisplayName("사용자 수 조회")
    void count_ReturnsCorrectCount() {
        // given
        User user1 = new User(null, "홍길동", "hong@example.com", 25);
        User user2 = new User(null, "김영희", "kim@example.com", 30);
        
        // when
        long initialCount = userRepository.count();
        userRepository.save(user1);
        long afterFirstSave = userRepository.count();
        userRepository.save(user2);
        long afterSecondSave = userRepository.count();

        // then
        assertThat(initialCount).isEqualTo(0L);
        assertThat(afterFirstSave).isEqualTo(1L);
        assertThat(afterSecondSave).isEqualTo(2L);
    }

    @Test
    @DisplayName("모든 사용자 조회")
    void findAll_ReturnsAllUsers() {
        // given
        User user1 = new User(null, "홍길동", "hong@example.com", 25);
        User user2 = new User(null, "김영희", "kim@example.com", 30);
        User user3 = new User(null, "이철수", "lee@example.com", 35);
        
        userRepository.save(user1);
        userRepository.save(user2);
        userRepository.save(user3);

        // when
        List<User> allUsers = userRepository.findAll();

        // then
        assertThat(allUsers).hasSize(3);
        assertThat(allUsers).extracting("name")
            .containsExactlyInAnyOrder("홍길동", "김영희", "이철수");
        assertThat(allUsers).extracting("email")
            .containsExactlyInAnyOrder("hong@example.com", "kim@example.com", "lee@example.com");
    }

    @Test
    @DisplayName("객체 불변성 보장 - 반환된 객체 수정이 저장소에 영향 없음")
    void save_ObjectImmutability_ModificationDoesNotAffectRepository() {
        // given
        User user = new User(null, "홍길동", "hong@example.com", 25);
        User savedUser = userRepository.save(user);

        // when
        savedUser.setName("변경된 이름");
        savedUser.setAge(99);

        // then
        Optional<User> foundUser = userRepository.findById(savedUser.getId());
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo("홍길동"); // 원본 유지
        assertThat(foundUser.get().getAge()).isEqualTo(25); // 원본 유지
    }

    @Test
    @DisplayName("빈 문자열 이메일로 저장")
    void save_EmptyEmail_Success() {
        // given
        User user = new User(null, "홍길동", "", 25);

        // when
        User savedUser = userRepository.save(user);

        // then
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getEmail()).isEqualTo("");
        
        // 빈 문자열 이메일로 검색
        boolean exists = userRepository.existsByEmail("");
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Repository 인터페이스 구현 확인")
    void implementsUserRepositoryInterface() {
        // then
        assertThat(userRepository).isInstanceOf(UserRepository.class);
    }
}
