package com.barberia.service_herramientas.model;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Herramienta del local")
public class Herramienta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre de la herramienta", example = "Máquina Inalámbrica Pro", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Schema(description = "Descripción", example = "Máquina de corte profesional inalámbrica")
    private String descripcion;

    @Schema(description = "Marca", example = "Wahl")
    private String marca;

    @Schema(description = "Modelo", example = "Senior Cordless")
    private String modelo;

    @Schema(description = "Fecha de adquisición", example = "2024-01-15")
    private LocalDate fechaAdquisicion;

    @Schema(description = "Indica si está activa", example = "true")
    private Boolean activo = true;

    @NotNull(message = "Debe asignar una categoría")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_herramienta_id")
    @Schema(description = "Categoría de la herramienta", requiredMode = Schema.RequiredMode.REQUIRED)
    private CategoriaHerramienta categoriaHerramienta;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_herramienta_id")
    @Schema(description = "Estado de la herramienta")
    private EstadoHerramienta estadoHerramienta;
}
