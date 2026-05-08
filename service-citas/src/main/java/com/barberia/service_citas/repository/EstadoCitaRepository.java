package com.barberia.service_citas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_citas.model.EstadoCita;

@Repository
public interface EstadoCitaRepository extends JpaRepository<EstadoCita, Long>
{

}
