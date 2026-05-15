package com.barberia.service_citas.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_citas.model.Cita;
import com.barberia.service_citas.service.CitaService;

@RestController
@RequestMapping("/citas")
public class CitaController
{
    @Autowired
    private CitaService citaService;

    @GetMapping
    public List<Cita> listar()
    {
        return citaService.listarTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cita> buscarPorId(@PathVariable Long id)
    {
        return citaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{clienteId}")
    public List<Cita> buscarPorCliente(@PathVariable Long clienteId)
    {
        return citaService.buscarPorCliente(clienteId);
    }

    @GetMapping("/barbero/{barberoId}")
    public List<Cita> buscarPorBarbero(@PathVariable Long barberoId)
    {
        return citaService.buscarPorBarbero(barberoId);
    }

    @GetMapping("/estado/{estadoId}")
    public List<Cita> buscarPorEstado(@PathVariable Long estadoId)
    {
        return citaService.buscarPorEstado(estadoId);
    }

    @PostMapping
    public Cita crear(@RequestBody Cita cita)
    {
        return citaService.guardar(cita);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cita> actualizar(@PathVariable Long id, @RequestBody Cita cita)
    {
        return citaService.buscarPorId(id)
                .map(existente -> {
                    cita.setId(id);
                    return ResponseEntity.ok(citaService.guardar(cita));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado/{estadoId}")
    public ResponseEntity<Cita> cambiarEstado(@PathVariable Long id, @PathVariable Long estadoId)
    {
        return citaService.cambiarEstado(id, estadoId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        if (citaService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        citaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
