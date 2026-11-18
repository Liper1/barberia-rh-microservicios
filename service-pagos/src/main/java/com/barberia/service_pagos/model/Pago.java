package com.barberia.service_pagos.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Pago asociado a una cita")
public class Pago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El ID de la cita es obligatorio")
    @Schema(description = "ID de la cita", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long citaId;

    @NotNull(message = "El monto es obligatorio")
    @Schema(description = "Monto en CLP", example = "8000", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal monto;

    @Schema(description = "Fecha y hora del pago", example = "2026-06-15T10:30:00")
    private LocalDateTime fechaPago;

    @Schema(description = "Observaciones", example = "Pago en efectivo")
    private String observaciones;

    @NotNull(message = "Debe asignar un método de pago")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "metodo_pago_id")
    @Schema(description = "Método de pago", requiredMode = Schema.RequiredMode.REQUIRED)
    private MetodoPago metodoPago;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_pago_id")
    @Schema(description = "Estado del pago")
    private EstadoPago estadoPago;

    @Transient
    @Schema(description = "Datos de la cita (cargados vía WebClient)", accessMode = Schema.AccessMode.READ_ONLY)
    private Object datosCita;

    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    private String tarjeta;

    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    private Long metodoPagoId;
}
