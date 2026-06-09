package com.barberia.service_clientes.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "tipo_cliente")
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Tipo de cliente")
public class TipoCliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre del tipo", example = "VIP", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;
}
