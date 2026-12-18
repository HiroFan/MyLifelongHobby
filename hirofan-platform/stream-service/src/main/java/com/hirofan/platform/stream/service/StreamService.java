package com.hirofan.platform.stream.service;

import com.hirofan.platform.common.core.exception.BizException;
import com.hirofan.platform.stream.config.MinioConfig;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class StreamService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    @Value("${hirofan.stream.preview-expiry:3600}")
    private int previewExpiry;

    public String getHlsPlaylistUrl(String hlsKey) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioConfig.getBucket().getHls())
                            .object(hlsKey)
                            .expiry(previewExpiry, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            throw new BizException("生成播放地址失败: " + e.getMessage());
        }
    }

    public StreamingResponseBody streamHlsSegment(String objectKey) {
        return outputStream -> {
            try (InputStream is = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucket().getHls())
                            .object(objectKey)
                            .build())) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, len);
                }
                outputStream.flush();
            } catch (Exception e) {
                log.error("HLS 分片流传输失败: {}", objectKey, e);
            }
        };
    }

    public StreamingResponseBody streamRawVideo(String objectKey) {
        return outputStream -> {
            try (InputStream is = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucket().getRaw())
                            .object(objectKey)
                            .build())) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, len);
                }
                outputStream.flush();
            } catch (Exception e) {
                log.error("原始视频流传输失败: {}", objectKey, e);
            }
        };
    }

    public String getRawPreviewUrl(String rawKey) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioConfig.getBucket().getRaw())
                            .object(rawKey)
                            .expiry(previewExpiry, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            throw new BizException("生成预览地址失败: " + e.getMessage());
        }
    }
}