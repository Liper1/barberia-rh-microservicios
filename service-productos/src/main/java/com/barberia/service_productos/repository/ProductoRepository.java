package com.barberia.service_productos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.barberia.service_productos.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long>
{
    List<Producto> findByActivoTrue();
    List<Producto> findByCategoriaProductoId(Long categoriaId);
}
