package com.hirofan.platform.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileDTO {

    @Size(max = 20, message = "昵称最多 20 字符")
    private String nickname;

    private String avatar;

    private String email;

    private String phone;

    @Size(max = 200, message = "简介最多 200 字符")
    private String bio;

    private String gender;

    private String birthday;
}