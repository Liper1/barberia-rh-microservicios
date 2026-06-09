package com.barberia.service_barberos.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Especialidad del barbero")
public class Especialidad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre de la especialidad es obligatorio")
    @Schema(description = "Nombre de la especialidad", example = "Corte Clásico", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;
}
