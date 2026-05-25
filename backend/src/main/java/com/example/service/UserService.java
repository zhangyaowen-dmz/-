
package com.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.dto.request.LoginRequest;
import com.example.dto.request.UserCreateRequest;
import com.example.dto.request.UserUpdateRequest;
import com.example.dto.response.LoginResponse;
import com.example.dto.response.UserResponse;
import com.example.entity.User;

public interface UserService extends IService<User> {

    LoginResponse login(LoginRequest request);

    UserResponse getCurrentUser();

    UserResponse createUser(UserCreateRequest request);

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);

    IPage<UserResponse> listUsers(int pageNum, int pageSize, String keyword);

}
