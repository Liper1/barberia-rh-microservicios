package com.barberia.service_herramientas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_herramientas.model.CategoriaHerramienta;

@Repository
public interface CategoriaHerramientaRepository extends JpaRepository<CategoriaHerramienta, Long>
{
}
