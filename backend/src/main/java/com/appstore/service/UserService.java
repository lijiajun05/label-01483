package com.appstore.service;

import com.appstore.dto.LoginRequest;
import com.appstore.dto.LoginResponse;
import com.appstore.dto.RegisterRequest;
import com.appstore.entity.User;
import com.appstore.exception.BusinessException;
import com.appstore.mapper.UserMapper;
import com.appstore.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername())
        );
        
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        String encryptedPassword = encryptPassword(request.getPassword());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        if (user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        long expireTime = System.currentTimeMillis() + 24 * 60 * 60 * 1000;
        
        return new LoginResponse(user.getId(), user.getUsername(), user.getNickname(), token, expireTime);
    }

    public LoginResponse register(RegisterRequest request) {
        // 检查用户名是否已存在
        Long count = userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encryptPassword(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setStatus(1);
        
        userMapper.insert(user);
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        long expireTime = System.currentTimeMillis() + 24 * 60 * 60 * 1000;
        
        return new LoginResponse(user.getId(), user.getUsername(), user.getNickname(), token, expireTime);
    }

    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex((password + "appstore_salt").getBytes(StandardCharsets.UTF_8));
    }
}
