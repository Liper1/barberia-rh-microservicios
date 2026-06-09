package com.barberia.service_pagos.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Método de pago")
public class MetodoPago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre del método es obligatorio")
    @Schema(description = "Nombre del método", example = "Efectivo", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;
}
