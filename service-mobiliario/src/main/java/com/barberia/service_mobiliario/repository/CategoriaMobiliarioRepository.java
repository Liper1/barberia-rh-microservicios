package com.barberia.service_mobiliario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_mobiliario.model.CategoriaMobiliario;

@Repository
public interface CategoriaMobiliarioRepository extends JpaRepository<CategoriaMobiliario, Long>
{
}
