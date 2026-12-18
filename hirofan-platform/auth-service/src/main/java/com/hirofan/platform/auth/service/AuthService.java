package com.hirofan.platform.auth.service;

import com.hirofan.platform.auth.dto.LoginDTO;
import com.hirofan.platform.auth.dto.LoginVO;
import com.hirofan.platform.auth.dto.RegisterDTO;

public interface AuthService {

    void register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);
}