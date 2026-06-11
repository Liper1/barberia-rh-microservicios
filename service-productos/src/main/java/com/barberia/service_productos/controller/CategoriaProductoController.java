package com.barberia.service_productos.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_productos.model.CategoriaProducto;
import com.barberia.service_productos.service.ProductoService;

@RestController
@RequestMapping("/productos/categorias")
@Tag(name = "Categorías de Producto", description = "Gestión de categorías de productos")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class CategoriaProductoController
{
    @Autowired
    private ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar categorías")
    public List<CategoriaProducto> listar() { return productoService.listarCategorias(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar categoría por ID")
    public ResponseEntity<CategoriaProducto> buscarPorId(@PathVariable Long id)
    {
        return productoService.buscarCategoriaPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear categoría")
    public CategoriaProducto crear(@Valid @RequestBody CategoriaProducto categoria)
    {
        return productoService.guardarCategoria(categoria);
    }
}
