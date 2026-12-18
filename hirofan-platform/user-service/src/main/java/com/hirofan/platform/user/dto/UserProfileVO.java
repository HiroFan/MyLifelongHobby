package com.hirofan.platform.user.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserProfileVO {

    private Long userId;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private String bio;
    private String gender;
    private String birthday;
    private Integer level;
    private Integer points;
    private LocalDateTime createTime;
}