package com.barberia.service_herramientas.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Estado de la herramienta")
public class EstadoHerramienta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre del estado es obligatorio")
    @Schema(description = "Nombre del estado", example = "Disponible", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;
}
