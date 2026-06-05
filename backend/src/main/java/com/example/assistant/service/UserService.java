package com.example.assistant.service;

import com.example.assistant.dto.LoginResponse;
import com.example.assistant.dto.UserLoginDTO;
import com.example.assistant.dto.UserRegisterDTO;

public interface UserService {

    void register(UserRegisterDTO dto);

    LoginResponse login(UserLoginDTO dto);
}
