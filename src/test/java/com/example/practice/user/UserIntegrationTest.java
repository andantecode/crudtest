package com.example.practice.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@DisplayName("User CRUD 통합 테스트 - Create")
class UserIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .build();
    }

    @Test
    @DisplayName("전체 플로우 테스트 - 정상적인 사용자 생성")
    void createUser_EndToEnd_Success() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "통합테스트");
        request.put("email", "integration@example.com");
        request.put("age", 25);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("통합테스트"))
                .andExpect(jsonPath("$.email").value("integration@example.com"))
                .andExpect(jsonPath("$.age").value(25));
    }

    @Test
    @DisplayName("전체 플로우 테스트 - 이메일 중복으로 실패")
    void createUser_EndToEnd_DuplicateEmail_Fail() throws Exception {
        // given - 첫 번째 사용자 생성
        Map<String, Object> firstRequest = new HashMap<>();
        firstRequest.put("name", "첫번째사용자");
        firstRequest.put("email", "duplicate2@example.com");
        firstRequest.put("age", 25);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isOk());

        // 두 번째 사용자 생성 시도 (같은 이메일)
        Map<String, Object> secondRequest = new HashMap<>();
        secondRequest.put("name", "두번째사용자");
        secondRequest.put("email", "duplicate2@example.com");
        secondRequest.put("age", 30);

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(secondRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("이미 존재하는 이메일입니다: duplicate2@example.com"));
    }

    @Test
    @DisplayName("전체 플로우 테스트 - Validation 실패")
    void createUser_EndToEnd_ValidationFail() throws Exception {
        // given
        Map<String, Object> request = new HashMap<>();
        request.put("name", "a"); // 너무 짧음
        request.put("email", "invalid-email"); // 잘못된 형식
        request.put("age", -5); // 음수

        // when & then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("입력값 검증에 실패했습니다"))
                .andExpect(jsonPath("$.errors").exists())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.age").exists());
    }
}
