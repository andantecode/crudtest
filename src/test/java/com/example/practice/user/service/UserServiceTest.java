package com.example.practice.user.service;

import com.example.practice.user.User;
import com.example.practice.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Create 테스트")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User savedUser;

    @BeforeEach
    void setUp() {
        savedUser = new User(1L, "홍길동", "hong@example.com", 25);
    }

    @Test
    @DisplayName("정상적인 사용자 생성")
    void createUser_Success() {
        // given
        String name = "홍길동";
        String email = "hong@example.com";
        Integer age = 25;
        
        given(userRepository.save(any(User.class))).willReturn(savedUser);

        // when
        User result = userService.createUser(name, email, age);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(name);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getAge()).isEqualTo(age);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("나이가 null인 사용자 생성")
    void createUser_WithNullAge_Success() {
        // given
        String name = "김영희";
        String email = "kim@example.com";
        Integer age = null;
        
        User userWithNullAge = new User(1L, name, email, null);
        given(userRepository.save(any(User.class))).willReturn(userWithNullAge);

        // when
        User result = userService.createUser(name, email, age);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(name);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getAge()).isNull();
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("이메일 중복 검사")
    void existsByEmail_ReturnTrue() {
        // given
        String email = "existing@example.com";
        given(userRepository.existsByEmail(email)).willReturn(true);

        // when
        boolean result = userService.existsByEmail(email);

        // then
        assertThat(result).isTrue();
        verify(userRepository).existsByEmail(email);
    }

    @Test
    @DisplayName("존재하지 않는 이메일 검사")
    void existsByEmail_ReturnFalse() {
        // given
        String email = "notexist@example.com";
        given(userRepository.existsByEmail(email)).willReturn(false);

        // when
        boolean result = userService.existsByEmail(email);

        // then
        assertThat(result).isFalse();
        verify(userRepository).existsByEmail(email);
    }

    @Test
    @DisplayName("Repository에서 예외 발생 시 처리")
    void createUser_RepositoryException() {
        // given
        String name = "홍길동";
        String email = "hong@example.com";
        Integer age = 25;
        
        given(userRepository.save(any(User.class)))
            .willThrow(new RuntimeException("데이터베이스 연결 오류"));

        // when & then
        assertThatThrownBy(() -> userService.createUser(name, email, age))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("데이터베이스 연결 오류");
    }
}
