package com.barberia.service_productos.model;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Producto de venta")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre del producto", example = "Cera Mate Strong", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Schema(description = "Descripción", example = "Cera de fijación fuerte")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @Schema(description = "Precio en CLP", example = "5990", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal precio;

    @Schema(description = "Stock disponible", example = "25")
    private Integer stock;

    @Schema(description = "Indica si está activo", example = "true")
    private Boolean activo = true;

    @NotNull(message = "Debe asignar una categoría")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_producto_id")
    @Schema(description = "Categoría del producto", requiredMode = Schema.RequiredMode.REQUIRED)
    private CategoriaProducto categoriaProducto;
}
