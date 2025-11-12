package com.jwt.yf.demojwt.services;

import com.jwt.yf.demojwt.dto.AuthResponse;
import com.jwt.yf.demojwt.dto.EventDTO;
import com.jwt.yf.demojwt.dto.LoginRequest;
import com.jwt.yf.demojwt.dto.RegisterRequest;
import com.jwt.yf.demojwt.repository.UserRepository;
import com.jwt.yf.demojwt.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.jwt.yf.demojwt.entities.User;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final NotifierEventService notifierEventService;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        String token = jwtService.getToken(user);
        //************************************
        notifierEventService.sendTest(EventDTO.builder()
                .idNotification(2L)
                .channelNotification("logged-in user")
                .emailUser(user.getUsername())
                .build().toString());
        //Retornamos el token generado:
        return AuthResponse.builder()
                .token(token)
                .build();
    }

    public AuthResponse register(RegisterRequest request) {
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .country(request.getCountry())
                .role(Role.USER)
                .build();

        User userSaved = userRepository.save(user);//guardo al usuario en la bd
        //*********************************************************
        notifierEventService.sendTest(EventDTO.builder()
                        .idNotification(1L)
                        .channelNotification("Registered user, copy and paste the JWT for login, update, and delete operations")
                        .emailUser(userSaved.getUsername())
                .build().toString());
        //***********************************************
        //Se retorna el token del servicio jwtService
        return AuthResponse.builder()
                .token(jwtService.getToken(user))
                .build();
    }
}
