package com.barberia.service_citas.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.barberia.service_citas.service.CitaService;

@Configuration
public class DataInitializer
{
    @Bean
    CommandLineRunner initEstadosCita(CitaService citaService)
    {
        return args -> {
            for (String nombre : new String[] {"Pendiente", "Confirmada", "Completada", "Cancelada"}) {
                citaService.estadoPorNombre(nombre);
            }
        };
    }
}
