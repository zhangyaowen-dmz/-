package com.example.controller;

import com.example.annotation.OperationLog;
import com.example.annotation.RateLimit;
import com.example.dto.request.LoginRequest;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.LoginResponse;
import com.example.service.UserService;
import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证接口", description = "用户登录/登出相关接口")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "根据用户名和密码进行登录，成功后返回token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功",
                    content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "400", description = "参数错误：用户名或密码不能为空"),
            @ApiResponse(responseCode = "401", description = "用户名或密码错误"),
            @ApiResponse(responseCode = "429", description = "请求过于频繁，请稍后重试")
    })
    @OperationLog(module = "认证", operation = "登录", description = "用户登录系统")
    @RateLimit(name = "login", limit = 10, refreshPeriod = "1m")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody 
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "登录请求参数", required = true)
            LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ApiResponse.success(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户退出登录，清除当前登录状态")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登出成功"),
            @ApiResponse(responseCode = "401", description = "未登录")
    })
    @OperationLog(module = "认证", operation = "登出", description = "用户退出登录")
    public ApiResponse<Void> logout() {
        StpUtil.checkLogin();
        StpUtil.logout();
        return ApiResponse.success(null);
    }

}