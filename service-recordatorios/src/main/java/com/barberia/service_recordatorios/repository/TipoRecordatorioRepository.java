package com.barberia.service_recordatorios.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_recordatorios.model.TipoRecordatorio;

@Repository
public interface TipoRecordatorioRepository extends JpaRepository<TipoRecordatorio, Long>
{
}
