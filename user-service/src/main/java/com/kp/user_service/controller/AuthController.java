package com.kp.user_service.controller;

import com.kp.user_service.dto.LoginDto;
import com.kp.user_service.dto.RegisterUserDto;
import com.kp.user_service.entities.User;
import com.kp.user_service.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterUserDto r){
        String response = authService.register(r);

        return new ResponseEntity<>(response , HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody LoginDto loginDto){
        User user = authService.login(loginDto);
        return new ResponseEntity<>(user , HttpStatus.OK);
    }
}

