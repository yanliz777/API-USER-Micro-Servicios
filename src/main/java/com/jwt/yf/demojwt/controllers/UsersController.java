package com.jwt.yf.demojwt.controllers;

import com.jwt.yf.demojwt.dto.*;
import com.jwt.yf.demojwt.repository.UserRepository;
import com.jwt.yf.demojwt.entities.User;
import com.jwt.yf.demojwt.services.AuthService;
import com.jwt.yf.demojwt.services.PasswordResetService;
import com.jwt.yf.demojwt.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UsersController {

    private final UserService userService;
    private final AuthService authService;
    private final PasswordResetService passwordResetService;


    private static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getFirstname(), u.getLastname(), u.getCountry(), u.getRole());
    }

    // Reto 4: listado con paginación (SIN admin: cualquier autenticado puede listar)
    @Operation(summary = "Listar usuarios (paginado)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "401", description = "No autenticado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @GetMapping("/{q}")
    @PreAuthorize("isAuthenticated()")
    public Page<User> list(@PathVariable("q") String q,
                           @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        Pageable safe = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                userService.sanitizeSort(pageable.getSort())
        );
        return userService.search(q, safe);
    }

    @Operation(summary = "Mi perfil", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "401", description = "No autenticado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @GetMapping("/me")
    public ResponseEntity<UserDto> me(@org.springframework.security.core.annotation.AuthenticationPrincipal User me) {
        return ResponseEntity.ok(toDto(me));
    }

    @Operation(summary = "Actualizar usuario (reemplazo)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Actualizado")
    @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "401", description = "No autenticado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "403", description = "Prohibido",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "404", description = "No encontrado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "409", description = "Conflict",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @PutMapping("/{id}")                           // <-- si también soportas PUT completo
    @PreAuthorize("@securityUtils.isSelf(#id)")
    public UserDto update(@PathVariable Integer id, @RequestBody @Valid UserUpdateRequest req) {
        return userService.update(id, req);
    }

    @Operation(summary = "Actualizar usuario (parcial)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Actualizado")
    @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "401", description = "No autenticado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "403", description = "Prohibido",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "404", description = "No encontrado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "409", description = "Conflict",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @PatchMapping("/{id}")
    @PreAuthorize("@securityUtils.isSelf(#id)")
    public UserDto patch(@Valid @PathVariable Integer id, @Valid @RequestBody UserUpdateRequest req) {
        return userService.patch(id, req);
    }

    // Eliminar (solo propietario se puede eliminar)
    @Operation(summary = "Eliminar usuario", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "401", description = "No autenticado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "403", description = "Prohibido",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "404", description = "No encontrado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @DeleteMapping("/{id}")
    @PreAuthorize("@securityUtils.isSelf(#id)")
    public ResponseEntity<Void> delete(@Valid @PathVariable Integer id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Crear Usuario")
    @ApiResponse(responseCode = "200", description = "Creado")
    @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @ApiResponse(responseCode = "409", description = "Conflict",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Message.class)))
    @PostMapping
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }


    // Reto 3: confirmar cambio
    @Operation(summary = "Olvido su contraseña, Confirme su cambio")
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> reset(@PathVariable(value = "id") String id, @RequestBody ResetPasswordRequest req) {
        passwordResetService.confirmReset(req.token(), req.newPassword());
        return ResponseEntity.noContent().build();
    }
}
