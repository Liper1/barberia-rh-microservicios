package com.barberia.service_auth.controller;

import com.barberia.service_auth.dto.AuthRequest;
import com.barberia.service_auth.model.Usuario;
import com.barberia.service_auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/aut")
@Tag(name = "Autenticación", description = "Registro de usuarios y login con token JWT")
@AllArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registrar")
    @Operation(summary = "Registrar un nuevo usuario", description = "Guarda el usuario con la contraseña cifrada con BCrypt")
    public ResponseEntity<String> registrar(@RequestBody Usuario usuario) {
        String result = authService.registrar(usuario);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida las credenciales y retorna un token JWT")
    public ResponseEntity<String> login(@RequestBody AuthRequest authRequest) {
        String token = authService.login(authRequest.getNombreUsuario(), authRequest.getContrasena());
        return ResponseEntity.ok(token);
    }
}