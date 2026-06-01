package com.barberia.service_recordatorios.model;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Recordatorio
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long citaId;
    private Long clienteId;
    private String mensaje;
    private LocalDateTime fechaEnvio;
    private Boolean enviado = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_recordatorio_id")
    private TipoRecordatorio tipoRecordatorio;

    @Transient
    private Object datosCita;

    @Transient
    private Object datosCliente;
}
