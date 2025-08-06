package com.example.practice.user.business;

import com.example.practice.user.User;
import com.example.practice.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserBusiness Create 테스트")
class UserBusinessTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserBusiness userBusiness;

    private User createdUser;

    @BeforeEach
    void setUp() {
        createdUser = new User(1L, "홍길동", "hong@example.com", 25);
    }

    @Test
    @DisplayName("정상적인 사용자 생성")
    void createUser_Success() {
        // given
        String name = "홍길동";
        String email = "hong@example.com";
        Integer age = 25;
        
        given(userService.existsByEmail(email)).willReturn(false);
        given(userService.createUser(name, email, age)).willReturn(createdUser);

        // when
        User result = userBusiness.createUser(name, email, age);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(name);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getAge()).isEqualTo(age);
        
        verify(userService).existsByEmail(email);
        verify(userService).createUser(name, email, age);
    }

    @Test
    @DisplayName("이메일 중복으로 인한 사용자 생성 실패")
    void createUser_DuplicateEmail_ThrowsException() {
        // given
        String name = "홍길동";
        String email = "hong@example.com";
        Integer age = 25;
        
        given(userService.existsByEmail(email)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> userBusiness.createUser(name, email, age))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("이미 존재하는 이메일입니다: " + email);
        
        verify(userService).existsByEmail(email);
        verify(userService, never()).createUser(name, email, age);
    }

    @Test
    @DisplayName("나이가 null인 경우 정상 생성")
    void createUser_WithNullAge_Success() {
        // given
        String name = "김영희";
        String email = "kim@example.com";
        Integer age = null;
        
        User userWithNullAge = new User(1L, name, email, null);
        given(userService.existsByEmail(email)).willReturn(false);
        given(userService.createUser(name, email, age)).willReturn(userWithNullAge);

        // when
        User result = userBusiness.createUser(name, email, age);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(name);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getAge()).isNull();
        
        verify(userService).existsByEmail(email);
        verify(userService).createUser(name, email, age);
    }

    @Test
    @DisplayName("UserService에서 예외 발생 시 처리")
    void createUser_ServiceException() {
        // given
        String name = "홍길동";
        String email = "hong@example.com";
        Integer age = 25;
        
        given(userService.existsByEmail(email)).willReturn(false);
        given(userService.createUser(name, email, age))
            .willThrow(new RuntimeException("서비스 계층 오류"));

        // when & then
        assertThatThrownBy(() -> userBusiness.createUser(name, email, age))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("서비스 계층 오류");
        
        verify(userService).existsByEmail(email);
        verify(userService).createUser(name, email, age);
    }

    @Test
    @DisplayName("이메일 존재 검사에서 예외 발생")
    void createUser_EmailExistsCheckException() {
        // given
        String name = "홍길동";
        String email = "hong@example.com";
        Integer age = 25;
        
        given(userService.existsByEmail(email))
            .willThrow(new RuntimeException("이메일 중복 검사 중 오류"));

        // when & then
        assertThatThrownBy(() -> userBusiness.createUser(name, email, age))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("이메일 중복 검사 중 오류");
        
        verify(userService).existsByEmail(email);
        verify(userService, never()).createUser(name, email, age);
    }

    @Test
    @DisplayName("빈 문자열 이메일로 중복 검사")
    void createUser_EmptyEmail_CheckDuplication() {
        // given
        String name = "홍길동";
        String email = "";
        Integer age = 25;
        
        given(userService.existsByEmail(email)).willReturn(false);
        given(userService.createUser(name, email, age)).willReturn(
            new User(1L, name, email, age)
        );

        // when
        User result = userBusiness.createUser(name, email, age);

        // then
        assertThat(result).isNotNull();
        verify(userService).existsByEmail(email);
        verify(userService).createUser(name, email, age);
    }
}
