package com.hirofan.platform.user.service;

import com.hirofan.platform.user.dto.UpdateProfileDTO;
import com.hirofan.platform.user.dto.UserProfileVO;

public interface UserProfileService {

    UserProfileVO getByUserId(Long userId);

    void update(Long userId, UpdateProfileDTO dto);

    void createDefault(Long userId, String nickname);
}