package com.barberia.service_mobiliario.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_mobiliario.model.CategoriaMobiliario;
import com.barberia.service_mobiliario.service.MobiliarioService;

@RestController
@RequestMapping("/mobiliario/categorias")
@Tag(name = "Categorías de Mobiliario", description = "Gestión de categorías de mobiliario")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class CategoriaMobiliarioController
{
    @Autowired
    private MobiliarioService mobiliarioService;

    @GetMapping
    @Operation(summary = "Listar categorías")
    public List<CategoriaMobiliario> listar() { return mobiliarioService.listarCategorias(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar categoría por ID")
    public ResponseEntity<CategoriaMobiliario> buscarPorId(@PathVariable Long id)
    {
        return mobiliarioService.buscarCategoriaPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear categoría")
    public CategoriaMobiliario crear(@Valid @RequestBody CategoriaMobiliario categoria)
    {
        return mobiliarioService.guardarCategoria(categoria);
    }
}
