package com.kp.user_service.services;

import com.kp.user_service.dto.LoginDto;
import com.kp.user_service.dto.RegisterUserDto;
import com.kp.user_service.entities.User;

public interface AuthService {

    public User login(LoginDto loginDto);

    public String register(RegisterUserDto registerUserDto);
}
