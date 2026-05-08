package com.barberia.service_pagos.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_pagos.model.MetodoPago;
import com.barberia.service_pagos.service.PagoService;

@RestController
@RequestMapping("/pagos/metodos")
public class MetodoPagoController
{
    @Autowired
    private PagoService pagoService;

    @GetMapping
    public List<MetodoPago> listar()
    {
        return pagoService.listarMetodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MetodoPago> buscarPorId(@PathVariable Long id)
    {
        return pagoService.buscarMetodoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public MetodoPago crear(@RequestBody MetodoPago metodo)
    {
        return pagoService.guardarMetodo(metodo);
    }
}
