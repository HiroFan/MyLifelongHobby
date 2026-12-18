package com.hirofan.platform.common.security.context;

import lombok.Data;

@Data
public class LoginUser {

    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Integer role;
}