package com.barberia.service_barberos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_barberos.model.Barbero;

@Repository
public interface BarberoRepository extends JpaRepository<Barbero, Long>
{
    List<Barbero> findByActivoTrue();
    Optional<Barbero> findByRut(String rut);
}
