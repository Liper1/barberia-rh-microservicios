package com.barberia.service_resenas.model;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Reseña de un cliente sobre su visita")
public class Resena {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El ID del cliente es obligatorio")
    @Schema(description = "ID del cliente", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long clienteId;

    @NotNull(message = "El ID del barbero es obligatorio")
    @Schema(description = "ID del barbero", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long barberoId;

    @Schema(description = "ID de la cita", example = "1")
    private Long citaId;

    @NotNull(message = "La puntuación es obligatoria")
    @Min(value = 1, message = "La puntuación mínima es 1")
    @Max(value = 5, message = "La puntuación máxima es 5")
    @Schema(description = "Puntuación del 1 al 5", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer puntuacion;

    @Schema(description = "Comentario", example = "Excelente servicio")
    private String comentario;

    @Schema(description = "Fecha de la reseña", example = "2026-06-01T11:00:00")
    private LocalDateTime fechaResena;

    @Schema(description = "Indica si está aprobada", example = "false")
    private Boolean aprobada = false;

    @Transient
    @Schema(description = "Datos del cliente", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosCliente;

    @Transient
    @Schema(description = "Datos del barbero", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosBarbero;

    @Transient
    @Schema(description = "Datos de la cita", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosCita;
}
