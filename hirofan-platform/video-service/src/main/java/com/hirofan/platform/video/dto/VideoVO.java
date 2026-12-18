package com.hirofan.platform.video.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class VideoVO {

    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String coverUrl;
    private String duration;
    private Long fileSize;
    private String resolution;
    private String category;
    private String tags;
    private Integer status;
    private Integer views;
    private Integer likes;
    private LocalDateTime createTime;
}