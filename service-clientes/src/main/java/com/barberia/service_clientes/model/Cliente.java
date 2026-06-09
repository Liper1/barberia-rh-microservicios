package com.barberia.service_clientes.model;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Cliente de la barbería")
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El RUT es obligatorio")
    @Schema(description = "RUT del cliente", example = "12345678-9", requiredMode = Schema.RequiredMode.REQUIRED)
    private String rut;

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombres", example = "Juan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Schema(description = "Apellidos", example = "Pérez González")
    private String apellidos;

    @Schema(description = "Teléfono", example = "+56912345678")
    private String telefono;

    @Email(message = "El email no es válido")
    @Schema(description = "Email", example = "juan@correo.com")
    private String email;

    @Schema(description = "Fecha de registro", example = "2026-01-15")
    private LocalDate fechaRegistro;

    @NotNull(message = "Debe asignar un tipo de cliente")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_cliente_id")
    @Schema(description = "Tipo de cliente", requiredMode = Schema.RequiredMode.REQUIRED)
    private TipoCliente tipoCliente;
}
