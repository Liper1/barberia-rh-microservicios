package com.barberia.service_resenas.model;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Resena
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long clienteId;
    private Long barberoId;
    private Long citaId;
    private Integer puntuacion;
    private String comentario;
    private LocalDateTime fechaResena;
    private Boolean aprobada = false;

    @Transient
    private Object datosCliente;

    @Transient
    private Object datosBarbero;

    @Transient
    private Object datosCita;
}
