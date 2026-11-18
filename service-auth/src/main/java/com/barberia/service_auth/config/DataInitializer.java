package com.barberia.service_auth.config;

import com.barberia.service_auth.model.Rol;
import com.barberia.service_auth.model.Usuario;
import com.barberia.service_auth.repository.RolRepository;
import com.barberia.service_auth.repository.UsuarioRepository;
import com.barberia.service_auth.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.HashSet;

@Configuration
public class DataInitializer {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner init(RolRepository rolRepository, UsuarioRepository usuarioRepository, AuthService authService) {
        return args -> {
            Rol adminRole = rolRepository.findByNombreRol("ADMIN")
                    .orElseGet(() -> {
                        Rol role = new Rol();
                        role.setNombreRol("ADMIN");
                        return rolRepository.save(role);
                    });

            Rol clienteRole = rolRepository.findByNombreRol("CLIENTE")
                    .orElseGet(() -> {
                        Rol role = new Rol();
                        role.setNombreRol("CLIENTE");
                        return rolRepository.save(role);
                    });

            if (usuarioRepository.findByNombreUsuario("admin").isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNombreUsuario("admin");
                admin.setContrasena("admin123");
                admin.setCorreo("admin@barberia.com");
                admin.setRoles(new HashSet<>(Arrays.asList(adminRole)));
                authService.registrar(admin);
                System.out.println("Admin user created: admin / admin123");
            }

            if (usuarioRepository.findByNombreUsuario("cliente").isEmpty()) {
                Usuario cliente = new Usuario();
                cliente.setNombreUsuario("cliente");
                cliente.setContrasena("cliente123");
                cliente.setCorreo("cliente@barberia.com");
                cliente.setRoles(new HashSet<>(Arrays.asList(clienteRole)));
                authService.registrar(cliente);
                System.out.println("Cliente user created: cliente / cliente123");
            }

            Rol barberoRole = rolRepository.findByNombreRol("BARBERO")
                    .orElseGet(() -> {
                        Rol role = new Rol();
                        role.setNombreRol("BARBERO");
                        return rolRepository.save(role);
                    });

            crearSiNoExiste(usuarioRepository, authService, "admin@duoc.cl", "admin123", "Administrador", adminRole);
            crearSiNoExiste(usuarioRepository, authService, "barbero@duoc.cl", "barbero1", "Barbero Duoc", barberoRole);
            crearSiNoExiste(usuarioRepository, authService, "cliente@gmail.com", "cliente1", "Cliente Demo", clienteRole);
        };
    }

    private void crearSiNoExiste(UsuarioRepository usuarioRepository, AuthService authService,
            String correo, String clave, String nombre, Rol rol) {
        if (usuarioRepository.findByCorreoIgnoreCase(correo).isPresent()) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(correo);
        usuario.setCorreo(correo);
        usuario.setContrasena(clave);
        usuario.setNombre(nombre);
        usuario.setRoles(new HashSet<>(Arrays.asList(rol)));
        authService.registrar(usuario);
    }
}
