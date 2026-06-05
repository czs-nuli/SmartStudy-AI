package com.example.assistant.service.impl;

import com.example.assistant.common.BusinessException;
import com.example.assistant.dto.LoginResponse;
import com.example.assistant.dto.UserLoginDTO;
import com.example.assistant.dto.UserRegisterDTO;
import com.example.assistant.entity.User;
import com.example.assistant.mapper.UserMapper;
import com.example.assistant.service.UserService;
import com.example.assistant.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void register(UserRegisterDTO dto) {
        User exists = userMapper.findByUsername(dto.getUsername());
        if (exists != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setRole("USER");
        userMapper.insert(user);
    }

    @Override
    public LoginResponse login(UserLoginDTO dto) {
        User user = userMapper.findByUsername(dto.getUsername());
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        String token = JwtUtil.generateToken(user.getId(), user.getUsername());
        return new LoginResponse(user.getId(), user.getUsername(), user.getNickname(), token);
    }
}
