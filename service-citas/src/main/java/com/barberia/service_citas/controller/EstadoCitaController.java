package com.barberia.service_citas.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_citas.model.EstadoCita;
import com.barberia.service_citas.service.CitaService;

@RestController
@RequestMapping("/citas/estados")
@Tag(name = "Estados de Cita", description = "Gestión de estados de citas")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class EstadoCitaController
{
    @Autowired
    private CitaService citaService;

    @GetMapping
    @Operation(summary = "Listar estados de cita")
    public List<EstadoCita> listar() { return citaService.listarEstados(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar estado por ID")
    public ResponseEntity<EstadoCita> buscarPorId(@PathVariable Long id)
    {
        return citaService.buscarEstadoPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear estado de cita")
    public EstadoCita crear(@Valid @RequestBody EstadoCita estado)
    {
        return citaService.guardarEstado(estado);
    }
}
