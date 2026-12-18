package com.hirofan.platform.video.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hirofan.platform.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_video")
public class Video extends BaseEntity {

    private Long userId;
    private String title;
    private String description;
    private String coverUrl;
    private String rawObjectKey;
    private String hlsObjectKey;
    private String duration;
    private Long fileSize;
    private String resolution;
    private String category;
    private String tags;
    private Integer status;
    private Integer views;
    private Integer likes;
    private Integer comments;
    private BigDecimal score;
}