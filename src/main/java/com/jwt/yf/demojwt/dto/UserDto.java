package com.jwt.yf.demojwt.dto;

import com.jwt.yf.demojwt.enums.Role;

public record UserDto(
        Integer id,
        String username,
        String firstname,
        String lastname,
        String country,
        Role role
) {}
