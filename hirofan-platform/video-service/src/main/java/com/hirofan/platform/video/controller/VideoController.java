package com.hirofan.platform.video.controller;

import com.hirofan.platform.common.core.result.PageResult;
import com.hirofan.platform.common.core.result.Result;
import com.hirofan.platform.common.security.context.UserContext;
import com.hirofan.platform.video.dto.VideoUploadDTO;
import com.hirofan.platform.video.dto.VideoVO;
import com.hirofan.platform.video.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "视频管理接口")
@RestController
@RequestMapping("/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    @Operation(summary = "上传视频")
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public Result<VideoVO> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "tags", required = false) String tags) {
        VideoUploadDTO dto = new VideoUploadDTO();
        dto.setTitle(title);
        dto.setDescription(description);
        dto.setCategory(category);
        dto.setTags(tags);
        return Result.success(videoService.upload(UserContext.getUserId(), file, dto));
    }

    @Operation(summary = "获取视频详情")
    @GetMapping("/{id}")
    public Result<VideoVO> getById(@PathVariable Long id) {
        videoService.incrementViews(id);
        return Result.success(videoService.getById(id));
    }

    @Operation(summary = "视频分页列表")
    @GetMapping
    public Result<PageResult<VideoVO>> pageList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.success(videoService.pageList(current, size, keyword, category));
    }

    @Operation(summary = "删除视频")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        videoService.delete(id, UserContext.getUserId());
        return Result.success();
    }

    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("video-service is running");
    }
}