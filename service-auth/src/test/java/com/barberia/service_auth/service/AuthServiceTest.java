package com.barberia.service_auth.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.barberia.service_auth.model.Rol;
import com.barberia.service_auth.model.Usuario;
import com.barberia.service_auth.repository.UsuarioRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class AuthServiceTest
{
    @Mock
    private UsuarioRepository usuarioRepository; // Simulamos el repositorio de usuarios

    @Mock
    private JwtService jwtService; // Simulamos el generador de tokens JWT

    @Mock
    private PasswordEncoder passwordEncoder; // Simulamos el cifrador de contraseñas

    @InjectMocks
    private AuthService authService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería registrar un usuario cifrando su contraseña")
    void registrarUsuarioTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("felipe");
        usuario.setContrasena("1234");

        // Simulamos el cifrado de la contraseña
        when(passwordEncoder.encode("1234")).thenReturn("hash-cifrado");

        // --- 2. EJECUCIÓN (Act) ---
        String resultado = authService.registrar(usuario);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertEquals("Usuario registrado", resultado);
        // La contraseña NUNCA debe guardarse en texto plano
        assertEquals("hash-cifrado", usuario.getContrasena());
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    @DisplayName("Debería retornar un token JWT cuando las credenciales son correctas")
    void loginExitosoTest()
    {
        // --- 1. PREPARACIÓN ---
        Rol rol = new Rol();
        rol.setNombreRol("ADMIN");

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("felipe");
        usuario.setCorreo("felipe@duoc.cl");
        usuario.setContrasena("hash-cifrado");
        usuario.getRoles().add(rol);

        // Simulamos que el usuario existe en la base de datos
        when(usuarioRepository.findByCorreoIgnoreCase("felipe@duoc.cl")).thenReturn(Optional.of(usuario));
        // Simulamos que la contraseña ingresada coincide con el hash guardado
        when(passwordEncoder.matches("1234", "hash-cifrado")).thenReturn(true);
        // Simulamos la generación del token
        when(jwtService.generarAccess(eq("felipe@duoc.cl"), anyList(), eq("ADMIN"), isNull(), isNull())).thenReturn("token-jwt-simulado");

        // --- 2. EJECUCIÓN ---
        String token = authService.login("felipe@duoc.cl", "1234");

        // --- 3. VERIFICACIÓN ---
        assertEquals("token-jwt-simulado", token);
        // El token debe generarse con el usuario y sus roles
        verify(jwtService, times(1)).generarAccess("felipe@duoc.cl", List.of("ADMIN"), "ADMIN", null, null);
    }

    @Test
    @DisplayName("Debería lanzar una excepción cuando la contraseña es incorrecta")
    void loginCredencialesInvalidasTest()
    {
        // --- 1. PREPARACIÓN ---
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("felipe");
        usuario.setContrasena("hash-cifrado");

        when(usuarioRepository.findByNombreUsuario("felipe")).thenReturn(Optional.of(usuario));
        // Simulamos que la contraseña NO coincide
        when(passwordEncoder.matches("clave-mala", "hash-cifrado")).thenReturn(false);

        // --- 2. EJECUCIÓN y 3. VERIFICACIÓN ---
        // El login debe fallar lanzando una excepción
        assertThrows(RuntimeException.class, () -> authService.login("felipe", "clave-mala"));
        // El token NUNCA debe generarse con credenciales inválidas
        verify(jwtService, never()).generarAccess(anyString(), anyList(), any(), any(), any());
    }
}
