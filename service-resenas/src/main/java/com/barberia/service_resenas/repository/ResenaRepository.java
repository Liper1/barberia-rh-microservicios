package com.barberia.service_resenas.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_resenas.model.Resena;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long>
{
    List<Resena> findByBarberoId(Long barberoId);
    List<Resena> findByClienteId(Long clienteId);
    List<Resena> findByCitaId(Long citaId);
    List<Resena> findByAprobadaTrue();
}
