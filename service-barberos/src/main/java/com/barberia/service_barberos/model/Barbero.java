package com.barberia.service_barberos.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Barbero del local")
public class Barbero {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El RUT es obligatorio")
    @Schema(description = "RUT del barbero", example = "44444444-4", requiredMode = Schema.RequiredMode.REQUIRED)
    private String rut;

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombres", example = "Pedro", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Schema(description = "Apellidos", example = "Silva")
    private String apellidos;

    @Schema(description = "Teléfono", example = "+56944444444")
    private String telefono;

    @Email(message = "El email no es válido")
    @Schema(description = "Email", example = "pedro@barberia.com")
    private String email;

    @Schema(description = "Indica si el barbero está activo", example = "true")
    private Boolean activo = true;

    @NotNull(message = "Debe asignar una especialidad")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "especialidad_id")
    @Schema(description = "Especialidad del barbero", requiredMode = Schema.RequiredMode.REQUIRED)
    private Especialidad especialidad;
}
