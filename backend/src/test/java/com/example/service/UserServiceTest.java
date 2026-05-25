package com.example.service;

import com.example.dto.request.LoginRequest;
import com.example.dto.request.UserCreateRequest;
import com.example.dto.response.LoginResponse;
import com.example.dto.response.UserResponse;
import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.service.impl.UserServiceImpl;
import com.example.test.MockDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = MockDataFactory.createMockUser();
    }

    @Test
    @DisplayName("登录测试 - 用户名密码正确")
    void testLogin_Success() {
        LoginRequest request = MockDataFactory.createLoginRequest("testuser", "password");
        
        when(userMapper.selectOne(any())).thenReturn(mockUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        LoginResponse response = userService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getNickname()).isEqualTo("测试用户");
    }

    @Test
    @DisplayName("登录测试 - 用户不存在")
    void testLogin_UserNotFound() {
        LoginRequest request = MockDataFactory.createLoginRequest("nonexistent", "password");
        
        when(userMapper.selectOne(any())).thenReturn(null);

        org.junit.jupiter.api.Assertions.assertThrows(
            RuntimeException.class,
            () -> userService.login(request)
        );
    }

    @Test
    @DisplayName("创建用户测试")
    void testCreateUser_Success() {
        UserCreateRequest request = MockDataFactory.createUserCreateRequest("newuser");
        
        when(userMapper.insert(any())).thenReturn(1);
        when(passwordEncoder.encode(anyString())).thenReturn("encrypted");

        UserResponse response = userService.createUser(request);

        assertThat(response).isNotNull();
        assertThat(response.getUsername()).isEqualTo("newuser");
    }

    @Test
    @DisplayName("获取用户信息测试")
    void testGetUserById_Success() {
        when(userMapper.selectById(1L)).thenReturn(mockUser);

        UserResponse response = userService.getUserById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("获取用户信息测试 - 用户不存在")
    void testGetUserById_NotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        org.junit.jupiter.api.Assertions.assertThrows(
            RuntimeException.class,
            () -> userService.getUserById(999L)
        );
    }
}