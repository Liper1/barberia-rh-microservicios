package com.barberia.service_auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barberia.service_auth.model.Usuario;


public interface UsuarioRepository  extends JpaRepository<Usuario, Long>
{
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    Optional<Usuario> findByCorreoIgnoreCase(String correo);
}