package com.hirofan.platform.user.controller;

import com.hirofan.platform.common.core.result.Result;
import com.hirofan.platform.common.security.context.UserContext;
import com.hirofan.platform.user.dto.UpdateProfileDTO;
import com.hirofan.platform.user.dto.UserProfileVO;
import com.hirofan.platform.user.entity.UserProfile;
import com.hirofan.platform.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "用户资料接口")
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService profileService;

    @Operation(summary = "获取当前用户资料")
    @GetMapping("/me")
    public Result<UserProfileVO> myProfile() {
        return Result.success(profileService.getByUserId(UserContext.getUserId()));
    }

    @Operation(summary = "获取指定用户资料")
    @GetMapping("/{userId}")
    public Result<UserProfileVO> getProfile(@PathVariable Long userId) {
        return Result.success(profileService.getByUserId(userId));
    }

    @Operation(summary = "更新当前用户资料")
    @PutMapping("/me")
    public Result<Void> updateMyProfile(@Valid @RequestBody UpdateProfileDTO dto) {
        profileService.update(UserContext.getUserId(), dto);
        return Result.success();
    }

    @Operation(summary = "内部接口-初始化用户资料")
    @PostMapping("/internal/init")
    public Result<Void> initProfile(@RequestBody java.util.Map<String, Object> req) {
        Long userId = Long.valueOf(req.get("userId").toString());
        String nickname = req.get("nickname") != null ? req.get("nickname").toString() : "";
        profileService.createDefault(userId, nickname);
        return Result.success();
    }

    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("user-service is running");
    }
}