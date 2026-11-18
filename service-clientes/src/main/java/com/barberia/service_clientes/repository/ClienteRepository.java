package com.barberia.service_clientes.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_clientes.model.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long>
{
    Optional<Cliente> findByRut(String rut);

    Optional<Cliente> findFirstByEmailIgnoreCase(String email);
}
