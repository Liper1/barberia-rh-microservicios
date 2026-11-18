package com.barberia.service_pagos.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.barberia.service_pagos.model.MetodoPago;
import com.barberia.service_pagos.repository.MetodoPagoRepository;
import com.barberia.service_pagos.service.PagoService;

@Configuration
public class DataInitializer
{
    @Bean
    CommandLineRunner initPagos(PagoService pagoService, MetodoPagoRepository metodoRepository)
    {
        return args -> {
            for (String nombre : new String[] {"Pendiente", "Pagado", "Rechazado", "Reembolsado"}) {
                pagoService.estadoPorNombre(nombre);
            }
            for (String nombre : new String[] {"Tarjeta de crédito", "Tarjeta de débito"}) {
                boolean existe = metodoRepository.findAll().stream().anyMatch(m -> nombre.equalsIgnoreCase(m.getNombre()));
                if (!existe) {
                    metodoRepository.save(new MetodoPago(null, nombre));
                }
            }
        };
    }
}
