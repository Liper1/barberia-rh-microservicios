package com.barberia.service_productos.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.barberia.service_productos.model.CategoriaProducto;
import com.barberia.service_productos.model.Producto;
import com.barberia.service_productos.repository.CategoriaProductoRepository;
import com.barberia.service_productos.repository.ProductoRepository;
import jakarta.transaction.Transactional;

@Service
public class ProductoService
{
    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaProductoRepository categoriaProductoRepository;

    public List<Producto> listarTodos()
    {
        return productoRepository.findAll();
    }

    public List<Producto> listarActivos()
    {
        return productoRepository.findByActivoTrue();
    }

    public Optional<Producto> buscarPorId(Long id)
    {
        return productoRepository.findById(id);
    }

    @Transactional
    public Producto guardar(Producto producto)
    {
        if (producto.getCategoriaProducto() != null && producto.getCategoriaProducto().getId() != null) {
            CategoriaProducto cat = categoriaProductoRepository
                    .findById(producto.getCategoriaProducto().getId())
                    .orElse(producto.getCategoriaProducto());
            producto.setCategoriaProducto(cat);
        }
        if (producto.getActivo() == null) {
            producto.setActivo(true);
        }
        return productoRepository.save(producto);
    }

    @Transactional
    public void eliminar(Long id)
    {
        productoRepository.deleteById(id);
    }

    public List<CategoriaProducto> listarCategorias()
    {
        return categoriaProductoRepository.findAll();
    }

    public Optional<CategoriaProducto> buscarCategoriaPorId(Long id)
    {
        return categoriaProductoRepository.findById(id);
    }

    @Transactional
    public CategoriaProducto guardarCategoria(CategoriaProducto categoria)
    {
        return categoriaProductoRepository.save(categoria);
    }
}
