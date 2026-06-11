package com.barberia.service_herramientas.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_herramientas.model.EstadoHerramienta;
import com.barberia.service_herramientas.service.HerramientaService;

@RestController
@RequestMapping("/herramientas/estados")
@Tag(name = "Estados de Herramienta", description = "Gestión de estados de herramientas")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class EstadoHerramientaController
{
    @Autowired
    private HerramientaService herramientaService;

    @GetMapping
    @Operation(summary = "Listar estados")
    public List<EstadoHerramienta> listar() { return herramientaService.listarEstados(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar estado por ID")
    public ResponseEntity<EstadoHerramienta> buscarPorId(@PathVariable Long id)
    {
        return herramientaService.buscarEstadoPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear estado")
    public EstadoHerramienta crear(@Valid @RequestBody EstadoHerramienta estado)
    {
        return herramientaService.guardarEstado(estado);
    }
}
