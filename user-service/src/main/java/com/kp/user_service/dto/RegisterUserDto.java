package com.kp.user_service.dto;


import lombok.Data;

import java.util.List;

@Data
public class RegisterUserDto {

    private String name;

    private String email;

    private String password;


}
