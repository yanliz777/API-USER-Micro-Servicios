package com.jwt.yf.demojwt.services;

import com.jwt.yf.demojwt.dto.EventDTO;
import com.jwt.yf.demojwt.dto.TokenDto;
import com.jwt.yf.demojwt.repository.UserRepository;
import com.jwt.yf.demojwt.entities.User;
import com.jwt.yf.demojwt.entities.PasswordResetToken;
import com.jwt.yf.demojwt.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepo;
    private final PasswordResetTokenRepository tokenRepo;
    private final PasswordEncoder passwordEncoder;
    private final NotifierEventService notifierEventService;

    // Genera token (15 min). Retorna opcionalmente para pruebas.
    public TokenDto startReset(String username) {
        Optional<User> userOpt = userRepo.findByUsername(username);
        // Respondemos igual aunque no exista para no revelar usuarios.
        if (userOpt.isEmpty()) {
            return null; // no exponemos nada
        }
        User user = userOpt.get();
        //*************
        notifierEventService.sendTest(EventDTO.builder()
                .idNotification(3L)
                .channelNotification("Se creo una clave momentánea para la recuperación de la contraseña, por favor copia y pegar y pega en el cuerpo del endpoint \"http://localhost:8080/api/users/{id}/password\"")
                .emailUser(user.getUsername())
                .build().toString());
        //****************************************
        String token = UUID.randomUUID().toString().replace("-", "");
        PasswordResetToken prt = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
                .used(false)
                .build();
        tokenRepo.save(prt);
        return new TokenDto(token, "/users/" + user.getId() + "/password"); // DEV: útil para probar en Postman
    }

    public void confirmReset(String token, String newPassword) {
        // Busca el token que se crea cuando se consume el servicio de forgot-password lo cual no genera
        // un token de jwt si no que propio del sistema
        PasswordResetToken prt = tokenRepo.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Token inválido"));

        if (prt.isUsed() || prt.getExpiresAt().isBefore(Instant.now())) {
            throw new ResponseStatusException(BAD_REQUEST, "Token expirado o usado");
        }
        User user = prt.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        prt.setUsed(true);
        //*************
        notifierEventService.sendTest(EventDTO.builder()
                .idNotification(4L)
                .channelNotification("The password was changed successfully.")
                .emailUser(user.getUsername())
                .build().toString());
        //****************************************
        tokenRepo.save(prt); // persistimos used=true
        userRepo.save(user);
    }
}
