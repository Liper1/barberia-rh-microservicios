package com.barberia.service_herramientas.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_herramientas.model.Herramienta;

@Repository
public interface HerramientaRepository extends JpaRepository<Herramienta, Long>
{
    List<Herramienta> findByActivoTrue();
    List<Herramienta> findByCategoriaHerramientaId(Long categoriaId);
    List<Herramienta> findByEstadoHerramientaId(Long estadoId);
}
