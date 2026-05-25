
package com.example.controller;

import com.example.dto.response.ApiResponse;
import com.example.util.MinioUtil;
import io.minio.errors.MinioException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final MinioUtil minioUtil;

    public FileController(MinioUtil minioUtil) {
        this.minioUtil = minioUtil;
    }

    @PostMapping("/upload")
    public ApiResponse<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException, NoSuchAlgorithmException, InvalidKeyException, MinioException {
        String url = minioUtil.upload(file);
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("filename", file.getOriginalFilename());
        return ApiResponse.success("上传成功", result);
    }

    @DeleteMapping("/delete")
    public ApiResponse<Void> delete(@RequestParam("objectName") String objectName) throws IOException, NoSuchAlgorithmException, InvalidKeyException, MinioException {
        minioUtil.delete(objectName);
        return ApiResponse.success("删除成功", null);
    }

}
