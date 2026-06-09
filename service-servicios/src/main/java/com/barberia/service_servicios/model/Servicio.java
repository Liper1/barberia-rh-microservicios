package com.barberia.service_servicios.model;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Servicio ofrecido por la barbería")
public class Servicio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre del servicio es obligatorio")
    @Schema(description = "Nombre del servicio", example = "Corte de cabello", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Schema(description = "Descripción del servicio", example = "Corte clásico con tijera")
    private String descripcion;

    @NotNull(message = "La duración es obligatoria")
    @Schema(description = "Duración en minutos", example = "30", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer duracion;

    @NotNull(message = "El precio es obligatorio")
    @Schema(description = "Precio en CLP", example = "8000", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal precio;

    @Schema(description = "Indica si el servicio está activo", example = "true")
    private Boolean activo = true;

    @NotNull(message = "Debe asignar una categoría")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    @Schema(description = "Categoría del servicio", requiredMode = Schema.RequiredMode.REQUIRED)
    private CategoriaServicio categoria;
}
