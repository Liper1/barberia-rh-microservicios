package com.barberia.service_recordatorios.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Tipo de recordatorio")
public class TipoRecordatorio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre del tipo es obligatorio")
    @Schema(description = "Nombre del tipo", example = "Email", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;
}
