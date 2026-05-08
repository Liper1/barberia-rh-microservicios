package com.barberia.service_pagos.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_pagos.model.Pago;
import com.barberia.service_pagos.service.PagoService;

@RestController
@RequestMapping("/pagos")
public class PagoController
{
    @Autowired
    private PagoService pagoService;

    @GetMapping
    public List<Pago> listar()
    {
        return pagoService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pago> buscarPorId(@PathVariable Long id)
    {
        return pagoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cita/{citaId}")
    public List<Pago> buscarPorCita(@PathVariable Long citaId)
    {
        return pagoService.buscarPorCita(citaId);
    }

    @GetMapping("/estado/{estadoId}")
    public List<Pago> buscarPorEstado(@PathVariable Long estadoId)
    {
        return pagoService.buscarPorEstado(estadoId);
    }

    @PostMapping
    public Pago crear(@RequestBody Pago pago)
    {
        return pagoService.guardar(pago);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pago> actualizar(@PathVariable Long id, @RequestBody Pago pago)
    {
        return pagoService.buscarPorId(id)
                .map(existente -> {
                    pago.setId(id);
                    return ResponseEntity.ok(pagoService.guardar(pago));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado/{estadoId}")
    public ResponseEntity<Pago> cambiarEstado(@PathVariable Long id, @PathVariable Long estadoId)
    {
        return pagoService.cambiarEstado(id, estadoId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        if (pagoService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        pagoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
