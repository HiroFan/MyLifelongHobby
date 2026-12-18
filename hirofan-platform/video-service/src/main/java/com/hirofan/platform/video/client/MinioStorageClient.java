package com.hirofan.platform.video.client;

import com.hirofan.platform.common.core.exception.BizException;
import com.hirofan.platform.video.config.MinioProperties;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class MinioStorageClient {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    public void ensureBucketExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("创建 MinIO bucket: {}", bucketName);
            }
        } catch (Exception e) {
            throw new BizException("MinIO bucket 初始化失败: " + e.getMessage());
        }
    }

    public String uploadRaw(MultipartFile file, String objectKey) {
        return upload(properties.getBucket().getRaw(), file, objectKey);
    }

    public String upload(String bucket, MultipartFile file, String objectKey) {
        ensureBucketExists(bucket);
        try (InputStream is = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectKey)
                            .stream(is, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            log.info("文件上传成功: {}/{}", bucket, objectKey);
            return objectKey;
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BizException("文件上传失败: " + e.getMessage());
        }
    }

    public InputStream download(String bucket, String objectKey) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder().bucket(bucket).object(objectKey).build()
            );
        } catch (Exception e) {
            throw new BizException("文件下载失败: " + e.getMessage());
        }
    }

    public void delete(String bucket, String objectKey) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder().bucket(bucket).object(objectKey).build()
            );
        } catch (Exception e) {
            log.warn("文件删除失败: {}/{}", bucket, objectKey);
        }
    }

    public String getPresignedUrl(String bucket, String objectKey, int expirySeconds) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucket)
                            .object(objectKey)
                            .expiry(expirySeconds, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            throw new BizException("生成预览地址失败: " + e.getMessage());
        }
    }

    public String getBucketRaw() {
        return properties.getBucket().getRaw();
    }

    public String getBucketHls() {
        return properties.getBucket().getHls();
    }
}