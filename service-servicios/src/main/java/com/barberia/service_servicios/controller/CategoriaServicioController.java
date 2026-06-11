package com.barberia.service_servicios.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_servicios.model.CategoriaServicio;
import com.barberia.service_servicios.service.ServicioService;

@RestController
@RequestMapping("/servicios/categorias")
@Tag(name = "Categorías de Servicio", description = "Gestión de categorías de servicios")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class CategoriaServicioController
{
    @Autowired
    private ServicioService servicioService;

    @GetMapping
    @Operation(summary = "Listar categorías")
    public List<CategoriaServicio> listar() { return servicioService.listarCategorias(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar categoría por ID")
    public ResponseEntity<CategoriaServicio> buscarPorId(@PathVariable Long id)
    {
        return servicioService.buscarCategoriaPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear categoría")
    public CategoriaServicio crear(@Valid @RequestBody CategoriaServicio categoria)
    {
        return servicioService.guardarCategoria(categoria);
    }
}
