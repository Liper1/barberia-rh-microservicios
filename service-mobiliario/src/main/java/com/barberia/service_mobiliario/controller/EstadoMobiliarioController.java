package com.barberia.service_mobiliario.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_mobiliario.model.EstadoMobiliario;
import com.barberia.service_mobiliario.service.MobiliarioService;

@RestController
@RequestMapping("/mobiliario/estados")
@Tag(name = "Estados de Mobiliario", description = "Gestión de estados de mobiliario")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class EstadoMobiliarioController
{
    @Autowired
    private MobiliarioService mobiliarioService;

    @GetMapping
    @Operation(summary = "Listar estados")
    public List<EstadoMobiliario> listar() { return mobiliarioService.listarEstados(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar estado por ID")
    public ResponseEntity<EstadoMobiliario> buscarPorId(@PathVariable Long id)
    {
        return mobiliarioService.buscarEstadoPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear estado")
    public EstadoMobiliario crear(@Valid @RequestBody EstadoMobiliario estado)
    {
        return mobiliarioService.guardarEstado(estado);
    }
}
