package com.barberia.service_herramientas.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_herramientas.model.CategoriaHerramienta;
import com.barberia.service_herramientas.service.HerramientaService;

@RestController
@RequestMapping("/herramientas/categorias")
@Tag(name = "Categorías de Herramienta", description = "Gestión de categorías de herramientas")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class CategoriaHerramientaController
{
    @Autowired
    private HerramientaService herramientaService;

    @GetMapping
    @Operation(summary = "Listar categorías")
    public List<CategoriaHerramienta> listar() { return herramientaService.listarCategorias(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar categoría por ID")
    public ResponseEntity<CategoriaHerramienta> buscarPorId(@PathVariable Long id)
    {
        return herramientaService.buscarCategoriaPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear categoría")
    public CategoriaHerramienta crear(@Valid @RequestBody CategoriaHerramienta categoria)
    {
        return herramientaService.guardarCategoria(categoria);
    }
}
