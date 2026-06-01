package com.barberia.service_recordatorios.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_recordatorios.model.Recordatorio;

@Repository
public interface RecordatorioRepository extends JpaRepository<Recordatorio, Long>
{
    List<Recordatorio> findByCitaId(Long citaId);
    List<Recordatorio> findByClienteId(Long clienteId);
    List<Recordatorio> findByEnviadoFalse();
    List<Recordatorio> findByEnviadoFalseAndFechaEnvioLessThanEqual(LocalDateTime ahora);
}
