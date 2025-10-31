package com.kp.user_service.services.impl;

import com.kp.user_service.Repository.UserRepository;
import com.kp.user_service.dto.LoginDto;
import com.kp.user_service.dto.RegisterUserDto;
import com.kp.user_service.entities.User;
import com.kp.user_service.enums.Role;
import com.kp.user_service.exceptions.ResourceNotFoundException;
import com.kp.user_service.security.JwtService;
import com.kp.user_service.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Override
    public User login(LoginDto loginDto) {

        User user = userRepository.findByEmail(loginDto.getEmail());

        if (user == null   || !user.getPassword().equals(loginDto.getPassword())){
            throw  new ResourceNotFoundException("invalid email or passwd");
        }

//        create jwt token


//        return jwtService.createToken(user);

        return user;
    }


    @Override
    public String register(RegisterUserDto registerUserDto) {

        boolean isUserExist = userRepository.existsByEmail(registerUserDto.getEmail());

        if(isUserExist) throw  new ResourceNotFoundException("user with this email already exist!!");

        User user = User.builder()
                .name(registerUserDto.getName())
                .role(Role.ROLE_USER)
                .email(registerUserDto.getEmail())
                .password(registerUserDto.getPassword())
                .build();

        userRepository.save(user);

        return "registration successful";
    }
}
