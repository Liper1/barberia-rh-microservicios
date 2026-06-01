package com.barberia.service_mobiliario.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_mobiliario.model.Mobiliario;
import com.barberia.service_mobiliario.service.MobiliarioService;

@RestController
@RequestMapping("/mobiliario")
public class MobiliarioController
{
    @Autowired
    private MobiliarioService mobiliarioService;

    @GetMapping
    public List<Mobiliario> listar()
    {
        return mobiliarioService.listarTodos();
    }

    @GetMapping("/activo")
    public List<Mobiliario> listarActivos()
    {
        return mobiliarioService.listarActivos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Mobiliario> buscarPorId(@PathVariable Long id)
    {
        return mobiliarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Mobiliario crear(@RequestBody Mobiliario mobiliario)
    {
        return mobiliarioService.guardar(mobiliario);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Mobiliario> actualizar(@PathVariable Long id, @RequestBody Mobiliario mobiliario)
    {
        return mobiliarioService.buscarPorId(id)
                .map(existente -> {
                    mobiliario.setId(id);
                    return ResponseEntity.ok(mobiliarioService.guardar(mobiliario));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        if (mobiliarioService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        mobiliarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
