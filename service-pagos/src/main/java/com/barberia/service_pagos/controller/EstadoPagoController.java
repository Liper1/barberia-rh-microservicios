package com.barberia.service_pagos.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_pagos.model.EstadoPago;
import com.barberia.service_pagos.service.PagoService;

@RestController
@RequestMapping("/pagos/estados")
@Tag(name = "Estados de Pago", description = "Gestión de estados de pago")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class EstadoPagoController
{
    @Autowired
    private PagoService pagoService;

    @GetMapping
    @Operation(summary = "Listar estados de pago")
    public List<EstadoPago> listar() { return pagoService.listarEstados(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar estado por ID")
    public ResponseEntity<EstadoPago> buscarPorId(@PathVariable Long id)
    {
        return pagoService.buscarEstadoPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear estado de pago")
    public EstadoPago crear(@Valid @RequestBody EstadoPago estado)
    {
        return pagoService.guardarEstado(estado);
    }
}
