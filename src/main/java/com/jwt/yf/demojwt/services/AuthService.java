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

/**
 * Servicio de autenticación
 * Maneja el registro y login de usuarios
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    // Inyección de dependencias (Spring las proporciona automáticamente)
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final NotifierEventService notifierEventService;
    private final EmailService emailService;  // ← NUEVO: Servicio para enviar emails

    /**
     * Método para hacer login (iniciar sesión)
     * 
     * @param request Contiene username y password
     * @return AuthResponse con el token JWT generado
     */
    public AuthResponse login(LoginRequest request) {
        // 1. Autenticamos al usuario (validamos username y password)
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getUsername(), 
                request.getPassword()
            )
        );
        
        // 2. Si la autenticación fue exitosa, buscamos el usuario en la BD
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        
        // 3. Generamos un nuevo token JWT para esta sesión
        String token = jwtService.getToken(user);
        
        // 4. Enviamos notificación a RabbitMQ (sistema de mensajería)
        notifierEventService.sendTest(EventDTO.builder()
                .idNotification(2L)
                .channelNotification("logged-in user")
                .emailUser(user.getUsername())
                .build().toString());
        
        // 5. ✨ NUEVO: Enviamos email de notificación de login
        //    Este email se envía de forma asíncrona (en segundo plano)
        //    No afecta el tiempo de respuesta del login
        emailService.sendLoginNotificationEmail(user.getUsername(), user.getFirstname());
        
        // 6. Retornamos el token generado al cliente
        return AuthResponse.builder()
                .token(token)
                .build();
    }

    /**
     * Método para registrar un nuevo usuario
     * 
     * @param request Contiene los datos del usuario (username, password, firstname, etc.)
     * @return AuthResponse con el token JWT generado (auto-login después del registro)
     */
    public AuthResponse register(RegisterRequest request) {
        // 1. Creamos el objeto User con los datos del registro
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))  // Encriptamos la contraseña
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .country(request.getCountry())
                .role(Role.USER)  // Por defecto, todos los nuevos usuarios tienen rol USER
                .build();

        // 2. Guardamos el usuario en la base de datos
        User userSaved = userRepository.save(user);
        
        // 3. Enviamos notificación a RabbitMQ
        notifierEventService.sendTest(EventDTO.builder()
                        .idNotification(1L)
                        .channelNotification("Registered user, copy and paste the JWT for login, update, and delete operations")
                        .emailUser(userSaved.getUsername())
                .build().toString());
        
        // 4. ✨ NUEVO: Enviamos email de bienvenida
        //    Este email se envía de forma asíncrona (en segundo plano)
        //    El usuario recibe su token inmediatamente sin esperar el email
        emailService.sendWelcomeEmail(userSaved.getUsername(), userSaved.getFirstname());
        
        // 5. Generamos un token JWT automáticamente (auto-login)
        //    El usuario puede usar la app inmediatamente sin hacer login
        return AuthResponse.builder()
                .token(jwtService.getToken(user))
                .build();
    }
}
