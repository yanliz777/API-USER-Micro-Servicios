package com.jwt.yf.demojwt.controllers;

import com.jwt.yf.demojwt.dto.AuthResponse;
import com.jwt.yf.demojwt.dto.LoginRequest;
import com.jwt.yf.demojwt.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Inicie sesión")
    @PostMapping("login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));
    }

}
