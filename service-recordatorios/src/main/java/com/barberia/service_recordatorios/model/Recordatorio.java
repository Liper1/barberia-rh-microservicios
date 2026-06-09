package com.barberia.service_recordatorios.model;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Recordatorio de cita")
public class Recordatorio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El ID de la cita es obligatorio")
    @Schema(description = "ID de la cita", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long citaId;

    @NotNull(message = "El ID del cliente es obligatorio")
    @Schema(description = "ID del cliente", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long clienteId;

    @Schema(description = "Mensaje del recordatorio", example = "Recuerda tu cita mañana a las 10:00")
    private String mensaje;

    @Schema(description = "Fecha y hora de envío programada", example = "2026-06-14T10:00:00")
    private LocalDateTime fechaEnvio;

    @Schema(description = "Indica si ya fue enviado", example = "false")
    private Boolean enviado = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_recordatorio_id")
    @Schema(description = "Tipo de recordatorio")
    private TipoRecordatorio tipoRecordatorio;

    @Transient
    @Schema(description = "Datos de la cita (cargados vía WebClient)", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosCita;

    @Transient
    @Schema(description = "Datos del cliente (cargados vía WebClient)", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosCliente;
}
