package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.annotation.OperationLog;
import com.example.dto.request.UserCreateRequest;
import com.example.dto.request.UserUpdateRequest;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.PageResponse;
import com.example.dto.response.UserResponse;
import com.example.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户CRUD操作接口，包括创建、查询、更新、删除用户")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ApiResponse<UserResponse> getUserById(
            @Parameter(description = "用户ID", example = "1", required = true) 
            @PathVariable Long id) {
        UserResponse response = userService.getUserById(id);
        return ApiResponse.success(response);
    }

    @PostMapping
    @Operation(summary = "创建用户", description = "创建新用户，用户名必须唯一")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "创建成功",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "409", description = "用户名已存在")
    })
    @OperationLog(module = "用户管理", operation = "创建", description = "创建新用户")
    public ApiResponse<UserResponse> createUser(
            @Valid @RequestBody 
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "用户创建请求", required = true)
            UserCreateRequest request) {
        UserResponse response = userService.createUser(request);
        return ApiResponse.success("创建成功", response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新用户", description = "更新指定用户的信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "更新成功",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    @OperationLog(module = "用户管理", operation = "更新", description = "更新用户信息")
    public ApiResponse<UserResponse> updateUser(
            @Parameter(description = "用户ID", example = "1", required = true) @PathVariable Long id, 
            @Valid @RequestBody 
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "用户更新请求", required = true)
            UserUpdateRequest request) {
        UserResponse response = userService.updateUser(id, request);
        return ApiResponse.success("更新成功", response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "删除指定用户")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "404", description = "用户不存在"),
            @ApiResponse(responseCode = "403", description = "无权限删除")
    })
    @OperationLog(module = "用户管理", operation = "删除", description = "删除用户")
    public ApiResponse<Void> deleteUser(
            @Parameter(description = "用户ID", example = "1", required = true) @PathVariable Long id) {
        userService.deleteUser(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping
    @Operation(summary = "分页查询用户", description = "根据条件分页查询用户列表，支持关键词搜索")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功",
                    content = @Content(schema = @Schema(implementation = PageResponse.class)))
    })
    public ApiResponse<PageResponse<UserResponse>> listUsers(
            @Parameter(description = "页码", example = "1") 
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量", example = "10") 
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "搜索关键词（用户名/昵称/邮箱）") 
            @RequestParam(required = false) String keyword) {
        IPage<UserResponse> page = userService.listUsers(pageNum, pageSize, keyword);
        return ApiResponse.success(PageResponse.of(page));
    }

}
