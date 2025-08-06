package com.example.practice.user.controller;

import com.example.practice.user.User;
import com.example.practice.user.business.UserBusiness;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@DisplayName("UserController Create 테스트")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserBusiness userBusiness;

    @Test
    @DisplayName("정상적인 사용자 생성 요청")
    void createUser_ValidRequest_Success() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "홍길동");
        request.put("email", "hong@example.com");
        request.put("age", 25);

        User createdUser = new User(1L, "홍길동", "hong@example.com", 25);
        given(userBusiness.createUser("홍길동", "hong@example.com", 25))
            .willReturn(createdUser);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("홍길동"))
                .andExpect(jsonPath("$.email").value("hong@example.com"))
                .andExpect(jsonPath("$.age").value(25));

        verify(userBusiness).createUser("홍길동", "hong@example.com", 25);
    }

    @Test
    @DisplayName("이름이 없는 경우 - Validation 실패")
    void createUser_MissingName_ValidationError() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("email", "hong@example.com");
        request.put("age", 25);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("입력값 검증에 실패했습니다"))
                .andExpect(jsonPath("$.errors.name").value("이름은 필수입니다"));

        verify(userBusiness, never()).createUser(null, "hong@example.com", 25);
    }

    @Test
    @DisplayName("이메일이 없는 경우 - Validation 실패")
    void createUser_MissingEmail_ValidationError() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "홍길동");
        request.put("age", 25);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("입력값 검증에 실패했습니다"))
                .andExpect(jsonPath("$.errors.email").value("이메일은 필수입니다"));

        verify(userBusiness, never()).createUser("홍길동", null, 25);
    }

    @Test
    @DisplayName("잘못된 이메일 형식 - Validation 실패")
    void createUser_InvalidEmailFormat_ValidationError() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "홍길동");
        request.put("email", "invalid-email");
        request.put("age", 25);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("입력값 검증에 실패했습니다"))
                .andExpect(jsonPath("$.errors.email").value("올바른 이메일 형식이 아닙니다"));

        verify(userBusiness, never()).createUser("홍길동", "invalid-email", 25);
    }

    @Test
    @DisplayName("이름이 너무 짧은 경우 - Validation 실패")
    void createUser_NameTooShort_ValidationError() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "a"); // 1글자
        request.put("email", "hong@example.com");
        request.put("age", 25);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("입력값 검증에 실패했습니다"))
                .andExpect(jsonPath("$.errors.name").value("이름은 2자 이상 50자 이하여야 합니다"));

        verify(userBusiness, never()).createUser("a", "hong@example.com", 25);
    }

    @Test
    @DisplayName("나이가 음수인 경우 - Validation 실패")
    void createUser_NegativeAge_ValidationError() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "홍길동");
        request.put("email", "hong@example.com");
        request.put("age", -1);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("입력값 검증에 실패했습니다"))
                .andExpect(jsonPath("$.errors.age").value("나이는 0 이상이어야 합니다"));

        verify(userBusiness, never()).createUser("홍길동", "hong@example.com", -1);
    }

    @Test
    @DisplayName("나이가 너무 큰 경우 - Validation 실패")
    void createUser_AgeTooLarge_ValidationError() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "홍길동");
        request.put("email", "hong@example.com");
        request.put("age", 200);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("입력값 검증에 실패했습니다"))
                .andExpect(jsonPath("$.errors.age").value("나이는 150 이하여야 합니다"));

        verify(userBusiness, never()).createUser("홍길동", "hong@example.com", 200);
    }

    @Test
    @DisplayName("여러 필드에 오류가 있는 경우 - 모든 Validation 실패")
    void createUser_MultipleValidationErrors() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", ""); // 빈 문자열
        request.put("email", "invalid"); // 잘못된 형식
        request.put("age", -5); // 음수

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("입력값 검증에 실패했습니다"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.age").exists());

        verify(userBusiness, never()).createUser("", "invalid", -5);
    }

    @Test
    @DisplayName("이메일 중복으로 인한 비즈니스 로직 실패")
    void createUser_DuplicateEmail_BusinessLogicError() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "홍길동");
        request.put("email", "duplicate@example.com");
        request.put("age", 25);

        given(userBusiness.createUser("홍길동", "duplicate@example.com", 25))
            .willThrow(new IllegalArgumentException("이미 존재하는 이메일입니다: duplicate@example.com"));

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("이미 존재하는 이메일입니다: duplicate@example.com"));

        verify(userBusiness).createUser("홍길동", "duplicate@example.com", 25);
    }

    @Test
    @DisplayName("나이 없이 사용자 생성 - 성공")
    void createUser_WithoutAge_Success() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "김영희");
        request.put("email", "kim@example.com");
        // age는 포함하지 않음

        User createdUser = new User(1L, "김영희", "kim@example.com", null);
        given(userBusiness.createUser("김영희", "kim@example.com", null))
            .willReturn(createdUser);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("김영희"))
                .andExpect(jsonPath("$.email").value("kim@example.com"))
                .andExpect(jsonPath("$.age").isEmpty());

        verify(userBusiness).createUser("김영희", "kim@example.com", null);
    }
}
