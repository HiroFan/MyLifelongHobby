package com.hirofan.platform.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hirofan.platform.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user_profile")
public class UserProfile extends BaseEntity {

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
}