package com.jwt.yf.demojwt.controllers;

import com.jwt.yf.demojwt.dto.ForgotPasswordRequest;
import com.jwt.yf.demojwt.dto.Message;
import com.jwt.yf.demojwt.dto.TokenDto;
import com.jwt.yf.demojwt.services.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tokens-recovery")
@RequiredArgsConstructor
public class TokenController {


    private final PasswordResetService passwordResetService;

    // Reto 3: iniciar recuperación
    @Operation(summary = "Olvido su contraseña, iniciar recuperacion")
    @PostMapping()
    public ResponseEntity<TokenDto> forgot(@RequestBody ForgotPasswordRequest req) {
        TokenDto token = passwordResetService.startReset(req.username());
        // Devolvemos 200 siempre. Para pruebas, incluimos token si existe.
        return ResponseEntity.ok(token);
    }
}
