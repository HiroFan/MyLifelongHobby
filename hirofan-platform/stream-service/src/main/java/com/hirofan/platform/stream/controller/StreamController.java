package com.hirofan.platform.stream.controller;

import com.hirofan.platform.common.core.result.Result;
import com.hirofan.platform.stream.service.StreamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Tag(name = "流媒体播放接口")
@RestController
@RequestMapping("/stream")
@RequiredArgsConstructor
public class StreamController {

    private final StreamService streamService;

    @Operation(summary = "获取 HLS m3u8 播放地址")
    @GetMapping("/hls/playlist")
    public Result<String> hlsPlaylist(@RequestParam String hlsKey) {
        return Result.success(streamService.getHlsPlaylistUrl(hlsKey));
    }

    @Operation(summary = "流式代理 HLS 分片 (m3u8)")
    @GetMapping(value = "/hls/{userId}/{videoId}/{filename:.+}", produces = "application/vnd.apple.mpegurl")
    public ResponseEntity<StreamingResponseBody> hlsSegment(@PathVariable String userId,
                                                             @PathVariable String videoId,
                                                             @PathVariable String filename) {
        String objectKey = userId + "/" + videoId + "/" + filename;
        StreamingResponseBody body = streamService.streamHlsSegment(objectKey);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.apple.mpegurl"))
                .body(body);
    }

    @Operation(summary = "流式代理 TS 分片")
    @GetMapping(value = "/ts/{userId}/{videoId}/{filename:.+}", produces = "video/mp2t")
    public ResponseEntity<StreamingResponseBody> tsSegment(@PathVariable String userId,
                                                           @PathVariable String videoId,
                                                           @PathVariable String filename) {
        String objectKey = userId + "/" + videoId + "/" + filename;
        StreamingResponseBody body = streamService.streamHlsSegment(objectKey);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("video/mp2t"))
                .body(body);
    }

    @Operation(summary = "原始视频流预览（直出）")
    @GetMapping(value = "/raw/{userId}/{filename:.+}")
    public ResponseEntity<StreamingResponseBody> rawVideo(@PathVariable String userId,
                                                           @PathVariable String filename) {
        String objectKey = userId + "/" + filename;
        StreamingResponseBody body = streamService.streamRawVideo(objectKey);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("video/mp4"))
                .body(body);
    }

    @Operation(summary = "生成原始视频预览地址")
    @GetMapping("/preview/url")
    public Result<String> previewUrl(@RequestParam String rawKey) {
        return Result.success(streamService.getRawPreviewUrl(rawKey));
    }

    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("stream-service is running");
    }
}