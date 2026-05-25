
package com.example.util;

import cn.hutool.core.util.IdUtil;
import io.minio.*;
import io.minio.errors.MinioException;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class MinioUtil {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    public MinioUtil(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    public String upload(MultipartFile file) throws IOException, NoSuchAlgorithmException, InvalidKeyException, MinioException {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFilename = IdUtil.fastUUID() + extension;
        String objectName = datePath + "/" + newFilename;

        ensureBucketExists(bucketName);

        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );

        return getPresignedUrl(objectName);
    }

    public String upload(InputStream inputStream, String filename) throws IOException, NoSuchAlgorithmException, InvalidKeyException, MinioException {
        String extension = filename.contains(".")
                ? filename.substring(filename.lastIndexOf("."))
                : "";
        
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFilename = IdUtil.fastUUID() + extension;
        String objectName = datePath + "/" + newFilename;

        ensureBucketExists(bucketName);

        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .stream(inputStream, -1, 10485760)
                        .build()
        );

        return getPresignedUrl(objectName);
    }

    public void delete(String objectName) throws IOException, NoSuchAlgorithmException, InvalidKeyException, MinioException {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .build()
        );
    }

    public String getPresignedUrl(String objectName) throws IOException, NoSuchAlgorithmException, InvalidKeyException, MinioException {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .object(objectName)
                        .expiry(60 * 60 * 24 * 7)
                        .build()
        );
    }

    public InputStream getObject(String objectName) throws IOException, NoSuchAlgorithmException, InvalidKeyException, MinioException {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .build()
        );
    }

    private void ensureBucketExists(String bucket) throws IOException, NoSuchAlgorithmException, InvalidKeyException, MinioException {
        if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
    }

}
