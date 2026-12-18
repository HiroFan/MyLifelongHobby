package com.hirofan.platform.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VideoUploadDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最多 100 字符")
    private String title;

    @Size(max = 500, message = "描述最多 500 字符")
    private String description;

    private String category;
    private String tags;
}