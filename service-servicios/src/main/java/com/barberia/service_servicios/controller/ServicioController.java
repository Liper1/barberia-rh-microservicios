package com.barberia.service_servicios.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_servicios.model.Servicio;
import com.barberia.service_servicios.service.ServicioService;

@RestController
@RequestMapping("/servicios")
public class ServicioController
{
    @Autowired
    private ServicioService servicioService;

    @GetMapping
    public List<Servicio> listar()
    {
        return servicioService.listarTodos();
    }

    @GetMapping("/activos")
    public List<Servicio> listarActivos()
    {
        return servicioService.listarActivos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Servicio> buscarPorId(@PathVariable Long id)
    {
        return servicioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Servicio crear(@RequestBody Servicio servicio)
    {
        return servicioService.guardar(servicio);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Servicio> actualizar(@PathVariable Long id, @RequestBody Servicio servicio)
    {
        return servicioService.buscarPorId(id)
                .map(existente -> {
                    servicio.setId(id);
                    return ResponseEntity.ok(servicioService.guardar(servicio));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        if (servicioService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        servicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
