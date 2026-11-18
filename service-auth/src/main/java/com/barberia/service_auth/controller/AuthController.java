package com.barberia.service_auth.controller;

import java.util.Map;

import com.barberia.service_auth.dto.AuthRequest;
import com.barberia.service_auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/aut")
@Tag(name = "Autenticación", description = "Registro de usuarios y login con token JWT")
@AllArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registrar")
    @Operation(summary = "Registrar un cliente", description = "Crea el usuario CLIENTE y su ficha en service-clientes")
    public ResponseEntity<Map<String, Object>> registrar(@RequestBody Map<String, String> datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrarCliente(datos));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida correo (o nombre de usuario) y clave; retorna access y refresh token")
    public ResponseEntity<Map<String, Object>> login(@RequestBody AuthRequest authRequest) {
        String identificador = authRequest.getCorreo() != null ? authRequest.getCorreo() : authRequest.getNombreUsuario();
        String clave = authRequest.getClave() != null ? authRequest.getClave() : authRequest.getContrasena();
        return ResponseEntity.ok(authService.loginCompleto(identificador, clave));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el access token", description = "Recibe {refreshToken} y entrega un par nuevo")
    public ResponseEntity<Map<String, Object>> refresh(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(authService.refrescar(body.get("refreshToken")));
    }

    @GetMapping("/yo")
    @Operation(summary = "Usuario de la sesión", description = "Usa la cabecera X-Usuario-Correo que pone el gateway")
    public ResponseEntity<Map<String, Object>> yo(@RequestHeader(value = "X-Usuario-Correo", required = false) String correo) {
        return ResponseEntity.ok(authService.yo(correo));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> error(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("mensaje", String.valueOf(e.getReason())));
    }
}
