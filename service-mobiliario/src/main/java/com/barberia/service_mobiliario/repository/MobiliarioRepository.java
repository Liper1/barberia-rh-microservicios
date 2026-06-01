package com.barberia.service_mobiliario.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_mobiliario.model.Mobiliario;

@Repository
public interface MobiliarioRepository extends JpaRepository<Mobiliario, Long>
{
    List<Mobiliario> findByActivoTrue();
    List<Mobiliario> findByCategoriaMobiliarioId(Long categoriaId);
    List<Mobiliario> findByEstadoMobiliarioId(Long estadoId);
}
