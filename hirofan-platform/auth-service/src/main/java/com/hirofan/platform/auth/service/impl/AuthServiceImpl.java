package com.hirofan.platform.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hirofan.platform.auth.dto.LoginDTO;
import com.hirofan.platform.auth.dto.LoginVO;
import com.hirofan.platform.auth.dto.RegisterDTO;
import com.hirofan.platform.auth.entity.User;
import com.hirofan.platform.auth.mapper.UserMapper;
import com.hirofan.platform.auth.service.AuthService;
import com.hirofan.platform.common.core.exception.BizException;
import com.hirofan.platform.common.security.jwt.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RestTemplate restTemplate;

    @Value("${hirofan.user-service.url:http://127.0.0.1:8082}")
    private String userServiceUrl;

    @Override
    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new BizException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(1);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);
        userMapper.insert(user);

        try {
            Map<String, Object> body = new HashMap<>();
            body.put("userId", user.getId());
            body.put("nickname", dto.getNickname());
            restTemplate.postForObject(
                    userServiceUrl + "/profile/internal/init",
                    body, String.class
            );
            log.info("用户资料初始化成功: userId={}", user.getId());
        } catch (Exception e) {
            log.warn("用户资料初始化失败，不影响注册: userId={}, err={}", user.getId(), e.getMessage());
        }

        log.info("用户注册成功: {}", dto.getUsername());
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (user.getStatus() == 0) {
            throw new BizException("账号已被禁用");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException("密码错误");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());
        String token = jwtUtil.generate(user.getId(), user.getUsername(), claims);

        log.info("用户登录成功: {}", user.getUsername());
        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname(), user.getAvatar());
    }
}