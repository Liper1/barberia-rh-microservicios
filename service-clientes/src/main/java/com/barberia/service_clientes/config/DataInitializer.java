package com.barberia.service_clientes.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.barberia.service_clientes.model.TipoCliente;
import com.barberia.service_clientes.repository.TipoClienteRepository;

@Configuration
public class DataInitializer
{
    @Bean
    CommandLineRunner initClientes(TipoClienteRepository tipoRepository)
    {
        return args -> {
            if (tipoRepository.count() == 0) {
                for (String nombre : new String[] {"Regular", "VIP", "Nuevo"}) {
                    tipoRepository.save(new TipoCliente(null, nombre));
                }
            }
        };
    }
}
