package com.hirofan.platform.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hirofan.platform.common.core.exception.BizException;
import com.hirofan.platform.user.dto.UpdateProfileDTO;
import com.hirofan.platform.user.dto.UserProfileVO;
import com.hirofan.platform.user.entity.UserProfile;
import com.hirofan.platform.user.mapper.UserProfileMapper;
import com.hirofan.platform.user.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileMapper profileMapper;

    @Override
    public UserProfileVO getByUserId(Long userId) {
        UserProfile profile = profileMapper.selectOne(
                new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, userId)
        );
        if (profile == null) {
            throw new BizException("用户资料不存在");
        }
        return toVO(profile);
    }

    @Override
    public void update(Long userId, UpdateProfileDTO dto) {
        UserProfile profile = profileMapper.selectOne(
                new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, userId)
        );
        if (profile == null) {
            throw new BizException("用户资料不存在");
        }
        if (dto.getNickname() != null) profile.setNickname(dto.getNickname());
        if (dto.getAvatar() != null) profile.setAvatar(dto.getAvatar());
        if (dto.getEmail() != null) profile.setEmail(dto.getEmail());
        if (dto.getPhone() != null) profile.setPhone(dto.getPhone());
        if (dto.getBio() != null) profile.setBio(dto.getBio());
        if (dto.getGender() != null) profile.setGender(dto.getGender());
        if (dto.getBirthday() != null) profile.setBirthday(dto.getBirthday());
        profile.setUpdateTime(LocalDateTime.now());
        profileMapper.updateById(profile);
    }

    @Override
    public void createDefault(Long userId, String nickname) {
        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        profile.setNickname(nickname);
        profile.setLevel(1);
        profile.setPoints(0);
        profile.setCreateTime(LocalDateTime.now());
        profile.setUpdateTime(LocalDateTime.now());
        profile.setDeleted(0);
        profileMapper.insert(profile);
    }

    private UserProfileVO toVO(UserProfile profile) {
        UserProfileVO vo = new UserProfileVO();
        BeanUtils.copyProperties(profile, vo);
        return vo;
    }
}