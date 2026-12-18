package com.hirofan.platform.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hirofan.platform.user.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {
}