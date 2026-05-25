package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.dto.response.DictResponse;
import com.example.service.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dict")
@Tag(name = "数据字典", description = "数据字典接口")
public class DictController {

    private final DictService dictService;

    public DictController(DictService dictService) {
        this.dictService = dictService;
    }

    @GetMapping("/types")
    @Operation(summary = "获取所有字典类型", description = "获取系统中所有的数据字典类型")
    public ApiResponse<List<DictResponse>> getAllTypes() {
        return ApiResponse.success(dictService.getAllDictTypes());
    }

    @GetMapping("/{dictType}")
    @Operation(summary = "获取字典列表", description = "根据字典类型获取字典列表")
    public ApiResponse<List<DictResponse>> getDictByType(
            @Parameter(description = "字典类型", required = true)
            @PathVariable String dictType) {
        return ApiResponse.success(dictService.getDictByType(dictType));
    }

    @GetMapping("/{dictType}/map")
    @Operation(summary = "获取字典映射", description = "根据字典类型获取键值映射")
    public ApiResponse<Map<String, String>> getDictMap(
            @Parameter(description = "字典类型", required = true)
            @PathVariable String dictType) {
        return ApiResponse.success(dictService.getDictMap(dictType));
    }

    @GetMapping("/{dictType}/name/{dictValue}")
    @Operation(summary = "获取字典名称", description = "根据字典类型和值获取名称")
    public ApiResponse<String> getDictName(
            @Parameter(description = "字典类型", required = true)
            @PathVariable String dictType,
            @Parameter(description = "字典值", required = true)
            @PathVariable String dictValue) {
        return ApiResponse.success(dictService.getDictName(dictType, dictValue));
    }

}