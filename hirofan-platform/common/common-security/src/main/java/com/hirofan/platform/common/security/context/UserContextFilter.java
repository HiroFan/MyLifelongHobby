package com.hirofan.platform.common.security.context;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class UserContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String userIdHeader = request.getHeader("X-User-Id");
            String usernameHeader = request.getHeader("X-Username");

            if (userIdHeader != null && !userIdHeader.isEmpty()) {
                LoginUser loginUser = new LoginUser();
                loginUser.setUserId(Long.valueOf(userIdHeader));
                loginUser.setUsername(usernameHeader);
                UserContext.set(loginUser);
            }

            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}