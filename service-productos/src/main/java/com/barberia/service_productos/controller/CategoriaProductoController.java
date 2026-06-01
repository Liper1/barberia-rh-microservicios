package com.barberia.service_productos.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_productos.model.CategoriaProducto;
import com.barberia.service_productos.service.ProductoService;

@RestController
@RequestMapping("/productos/categorias")
public class CategoriaProductoController
{
    @Autowired
    private ProductoService productoService;

    @GetMapping
    public List<CategoriaProducto> listar()
    {
        return productoService.listarCategorias();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaProducto> buscarPorId(@PathVariable Long id)
    {
        return productoService.buscarCategoriaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CategoriaProducto crear(@RequestBody CategoriaProducto categoria)
    {
        return productoService.guardarCategoria(categoria);
    }
}
