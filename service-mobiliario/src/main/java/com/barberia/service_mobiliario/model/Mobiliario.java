package com.barberia.service_mobiliario.model;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Mobiliario del local")
public class Mobiliario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre del mobiliario", example = "Silla Barbero Clásica", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Schema(description = "Descripción", example = "Silla hidráulica reclinable")
    private String descripcion;

    @Schema(description = "Marca", example = "Takara Belmont")
    private String marca;

    @Schema(description = "Modelo", example = "Empress")
    private String modelo;

    @Schema(description = "Fecha de adquisición", example = "2024-06-01")
    private LocalDate fechaAdquisicion;

    @Schema(description = "Indica si está activo", example = "true")
    private Boolean activo = true;

    @NotNull(message = "Debe asignar una categoría")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_mobiliario_id")
    @Schema(description = "Categoría del mobiliario", requiredMode = Schema.RequiredMode.REQUIRED)
    private CategoriaMobiliario categoriaMobiliario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_mobiliario_id")
    @Schema(description = "Estado del mobiliario")
    private EstadoMobiliario estadoMobiliario;
}
