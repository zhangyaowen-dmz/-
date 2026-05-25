package com.example.test;

import com.example.dto.request.LoginRequest;
import com.example.dto.request.UserCreateRequest;
import com.example.dto.request.UserUpdateRequest;
import com.example.entity.User;

import java.time.LocalDateTime;

public class MockDataFactory {

    public static User createMockUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encryptedPassword");
        user.setNickname("测试用户");
        user.setEmail("test@example.com");
        user.setPhone("13800138000");
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }

    public static User createMockUser(Long id, String username) {
        User user = createMockUser();
        user.setId(id);
        user.setUsername(username);
        return user;
    }

    public static LoginRequest createLoginRequest(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }

    public static UserCreateRequest createUserCreateRequest(String username) {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername(username);
        request.setPassword("password123");
        request.setNickname("昵称" + username);
        request.setEmail(username + "@example.com");
        request.setPhone("13800138000");
        return request;
    }

    public static UserUpdateRequest createUserUpdateRequest() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setNickname("更新后的昵称");
        request.setEmail("updated@example.com");
        request.setPhone("13900139000");
        request.setStatus(1);
        return request;
    }
}