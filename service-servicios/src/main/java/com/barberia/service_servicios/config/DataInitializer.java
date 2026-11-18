package com.barberia.service_servicios.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.barberia.service_servicios.model.CategoriaServicio;
import com.barberia.service_servicios.model.Servicio;
import com.barberia.service_servicios.repository.CategoriaServicioRepository;
import com.barberia.service_servicios.repository.ServicioRepository;

@Configuration
public class DataInitializer
{
    @Bean
    CommandLineRunner initServicios(CategoriaServicioRepository categoriaRepository, ServicioRepository servicioRepository)
    {
        return args -> {
            if (servicioRepository.count() > 0) {
                return;
            }
            CategoriaServicio cortes = categoriaRepository.save(new CategoriaServicio(null, "Cortes"));
            CategoriaServicio barba = categoriaRepository.save(new CategoriaServicio(null, "Barba"));
            CategoriaServicio tratamientos = categoriaRepository.save(new CategoriaServicio(null, "Tratamientos"));
            servicioRepository.save(new Servicio(null, "Corte de cabello", "Corte clásico a tijera o máquina", 30, new BigDecimal("5000"), true, cortes));
            servicioRepository.save(new Servicio(null, "Corte degradado", "Fade o degradado moderno", 45, new BigDecimal("7000"), true, cortes));
            servicioRepository.save(new Servicio(null, "Arreglo de barba", "Perfilado y arreglo de barba", 20, new BigDecimal("4500"), true, barba));
            servicioRepository.save(new Servicio(null, "Afeitado clásico", "Afeitado con navaja y toalla caliente", 30, new BigDecimal("6000"), true, barba));
            servicioRepository.save(new Servicio(null, "Tratamiento capilar", "Hidratación profunda del cabello", 40, new BigDecimal("9000"), true, tratamientos));
        };
    }
}
