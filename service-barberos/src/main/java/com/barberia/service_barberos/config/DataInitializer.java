package com.barberia.service_barberos.config;

import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.barberia.service_barberos.model.Barbero;
import com.barberia.service_barberos.model.Especialidad;
import com.barberia.service_barberos.model.HorarioBarbero;
import com.barberia.service_barberos.repository.BarberoRepository;
import com.barberia.service_barberos.repository.EspecialidadRepository;
import com.barberia.service_barberos.repository.HorarioBarberoRepository;

@Configuration
public class DataInitializer
{
    private static final String[] DIAS = {"LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO"};

    @Bean
    CommandLineRunner initBarberos(BarberoRepository barberoRepository, EspecialidadRepository especialidadRepository,
            HorarioBarberoRepository horarioRepository)
    {
        return args -> {
            Especialidad especialidad = especialidadRepository.findAll().stream().findFirst()
                    .orElseGet(() -> especialidadRepository.save(new Especialidad(null, "Corte Clásico")));
            if (barberoRepository.count() == 0) {
                crear(barberoRepository, horarioRepository, especialidad, "44444444-4", "Pedro", "Silva", "pedro.silva@barberia.com");
                crear(barberoRepository, horarioRepository, especialidad, "55555555-5", "Diego", "Fuentes", "diego.fuentes@barberia.com");
            }
            boolean existeDemo = barberoRepository.findAll().stream()
                    .anyMatch(b -> "barbero@duoc.cl".equalsIgnoreCase(b.getEmail()));
            if (!existeDemo) {
                crear(barberoRepository, horarioRepository, especialidad, "12345678-5", "Matías", "Rojas", "barbero@duoc.cl");
            }
        };
    }

    private void crear(BarberoRepository barberoRepository, HorarioBarberoRepository horarioRepository,
            Especialidad especialidad, String rut, String nombres, String apellidos, String email)
    {
        Barbero barbero = barberoRepository.save(new Barbero(null, rut, nombres, apellidos, "900000000", email, true, especialidad));
        for (String dia : DIAS) {
            horarioRepository.save(new HorarioBarbero(null, dia, LocalTime.of(9, 0), LocalTime.of(19, 0), barbero));
        }
    }
}
