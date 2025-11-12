package com.jwt.yf.demojwt.controllers;

import com.jwt.yf.demojwt.services.NotifierEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test/rabbit")
@RequiredArgsConstructor
public class TestRabbitController {

    private final NotifierEventService notifier;

    @PostMapping("/send")
    public ResponseEntity<String> send(@RequestParam(defaultValue = "Hola Rabbit!") String msg) {
        notifier.sendTest(msg);
        return ResponseEntity.ok("Enviado: " + msg);
    }
}

