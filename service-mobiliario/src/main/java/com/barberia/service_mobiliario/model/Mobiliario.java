package com.barberia.service_mobiliario.model;

import java.time.LocalDate;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Mobiliario
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String descripcion;
    private String marca;
    private String modelo;
    private LocalDate fechaAdquisicion;
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_mobiliario_id")
    private CategoriaMobiliario categoriaMobiliario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_mobiliario_id")
    private EstadoMobiliario estadoMobiliario;
}
