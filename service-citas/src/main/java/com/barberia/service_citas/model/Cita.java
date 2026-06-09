package com.barberia.service_citas.model;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Cita agendada en la barbería")
public class Cita {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El ID del cliente es obligatorio")
    @Schema(description = "ID del cliente", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long clienteId;

    @NotNull(message = "El ID del barbero es obligatorio")
    @Schema(description = "ID del barbero", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long barberoId;

    @NotNull(message = "El ID del servicio es obligatorio")
    @Schema(description = "ID del servicio", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long servicioId;

    @NotNull(message = "La fecha y hora son obligatorias")
    @Schema(description = "Fecha y hora de la cita", example = "2026-06-15T10:00:00")
    private LocalDateTime fechaHora;

    @Schema(description = "Observaciones adicionales", example = "Primera visita")
    private String observaciones;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_cita_id")
    @Schema(description = "Estado actual de la cita")
    private EstadoCita estadoCita;

    @Transient
    @Schema(description = "Datos del cliente (cargados vía WebClient)", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosCliente;

    @Transient
    @Schema(description = "Datos del barbero (cargados vía WebClient)", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosBarbero;

    @Transient
    @Schema(description = "Datos del servicio (cargados vía WebClient)", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosServicio;
}
