package com.barberia.service_citas.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_citas.model.Cita;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long>
{
    List<Cita> findByClienteId(Long clienteId);
    List<Cita> findByBarberoId(Long barberoId);
    List<Cita> findByEstadoCitaId(Long estadoCitaId);
}
