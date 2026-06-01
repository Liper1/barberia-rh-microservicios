package com.barberia.service_herramientas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_herramientas.model.EstadoHerramienta;

@Repository
public interface EstadoHerramientaRepository extends JpaRepository<EstadoHerramienta, Long>
{
}
