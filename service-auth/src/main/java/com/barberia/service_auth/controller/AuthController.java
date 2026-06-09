package com.barberia.service_auth.controller;

import com.barberia.service_auth.dto.AuthRequest;
import com.barberia.service_auth.model.Usuario;
import com.barberia.service_auth.service.AuthService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/aut")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registrar")
    public ResponseEntity<String> registrar(@RequestBody Usuario usuario) {
        String result = authService.registrar(usuario);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody AuthRequest authRequest) {
        String token = authService.login(authRequest.getNombreUsuario(), authRequest.getContrasena());
        return ResponseEntity.ok(token);
    }
}