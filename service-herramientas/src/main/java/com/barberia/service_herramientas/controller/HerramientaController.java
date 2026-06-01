package com.barberia.service_herramientas.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_herramientas.model.Herramienta;
import com.barberia.service_herramientas.service.HerramientaService;

@RestController
@RequestMapping("/herramientas")
public class HerramientaController
{
    @Autowired
    private HerramientaService herramientaService;

    @GetMapping
    public List<Herramienta> listar()
    {
        return herramientaService.listarTodas();
    }

    @GetMapping("/activas")
    public List<Herramienta> listarActivas()
    {
        return herramientaService.listarActivas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Herramienta> buscarPorId(@PathVariable Long id)
    {
        return herramientaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Herramienta crear(@RequestBody Herramienta herramienta)
    {
        return herramientaService.guardar(herramienta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Herramienta> actualizar(@PathVariable Long id, @RequestBody Herramienta herramienta)
    {
        return herramientaService.buscarPorId(id)
                .map(existente -> {
                    herramienta.setId(id);
                    return ResponseEntity.ok(herramientaService.guardar(herramienta));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        if (herramientaService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        herramientaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
