package com.barberia.service_pagos.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_pagos.model.MetodoPago;
import com.barberia.service_pagos.service.PagoService;

@RestController
@RequestMapping("/pagos/metodos")
@Tag(name = "Métodos de Pago", description = "Gestión de métodos de pago")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class MetodoPagoController
{
    @Autowired
    private PagoService pagoService;

    @GetMapping
    @Operation(summary = "Listar métodos de pago")
    public List<MetodoPago> listar() { return pagoService.listarMetodos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar método por ID")
    public ResponseEntity<MetodoPago> buscarPorId(@PathVariable Long id)
    {
        return pagoService.buscarMetodoPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear método de pago")
    public MetodoPago crear(@Valid @RequestBody MetodoPago metodo)
    {
        return pagoService.guardarMetodo(metodo);
    }
}
