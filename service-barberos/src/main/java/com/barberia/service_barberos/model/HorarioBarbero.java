package com.barberia.service_barberos.model;

import java.time.LocalTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Data @AllArgsConstructor @NoArgsConstructor
@Schema(description = "Horario de trabajo de un barbero")
public class HorarioBarbero {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El día de la semana es obligatorio")
    @Schema(description = "Día de la semana", example = "LUNES", requiredMode = Schema.RequiredMode.REQUIRED)
    private String diaSemana;

    @NotNull(message = "La hora de inicio es obligatoria")
    @Schema(description = "Hora de inicio", example = "09:00")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    @Schema(description = "Hora de fin", example = "18:00")
    private LocalTime horaFin;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "barbero_id")
    private Barbero barbero;
}
