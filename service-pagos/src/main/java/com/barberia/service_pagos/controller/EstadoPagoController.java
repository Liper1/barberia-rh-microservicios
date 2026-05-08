package com.barberia.service_pagos.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_pagos.model.EstadoPago;
import com.barberia.service_pagos.service.PagoService;

@RestController
@RequestMapping("/pagos/estados")
public class EstadoPagoController
{
    @Autowired
    private PagoService pagoService;

    @GetMapping
    public List<EstadoPago> listar()
    {
        return pagoService.listarEstados();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoPago> buscarPorId(@PathVariable Long id)
    {
        return pagoService.buscarEstadoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public EstadoPago crear(@RequestBody EstadoPago estado)
    {
        return pagoService.guardarEstado(estado);
    }
}
