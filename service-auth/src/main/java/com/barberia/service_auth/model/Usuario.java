package com.barberia.service_auth.model;

import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor // Requerido por JPA
@AllArgsConstructor // Útil para crear instancias rápidamente
@ToString(exclude = "roles") // IMPORTANTE: Evita bucles infinitos y errores de carga perezosa
@EqualsAndHashCode(onlyExplicitlyIncluded = true) // Solo usa los campos marcados para comparar
public class Usuario
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include // El ID es lo que define si un usuario es "igual" a otro en la BD
    private Long id;
    @Column(name = "nombre_usuario", unique = true, nullable = false)
    private String nombreUsuario;
    @Column(name = "contrasena", nullable = false)
    private String contrasena;
    @Column(unique = true, nullable = false)
    private String correo;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "usuario_roles",
        joinColumns = @JoinColumn(name = "usuario_id"),
        inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    private Set<Rol> roles = new HashSet<>();

    private String nombre;

    private Long clienteId;

    private Long barberoId;
}