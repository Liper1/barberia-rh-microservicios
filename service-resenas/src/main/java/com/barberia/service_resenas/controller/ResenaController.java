package com.barberia.service_resenas.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_resenas.model.Resena;
import com.barberia.service_resenas.service.ResenaService;

@RestController
@RequestMapping("/resenas")
public class ResenaController
{
    @Autowired
    private ResenaService resenaService;

    @GetMapping
    public List<Resena> listar()
    {
        return resenaService.listarTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resena> buscarPorId(@PathVariable Long id)
    {
        return resenaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/barbero/{barberoId}")
    public List<Resena> buscarPorBarbero(@PathVariable Long barberoId)
    {
        return resenaService.buscarPorBarbero(barberoId);
    }

    @GetMapping("/cliente/{clienteId}")
    public List<Resena> buscarPorCliente(@PathVariable Long clienteId)
    {
        return resenaService.buscarPorCliente(clienteId);
    }

    @GetMapping("/aprobadas")
    public List<Resena> listarAprobadas()
    {
        return resenaService.listarAprobadas();
    }

    @PostMapping
    public Resena crear(@RequestBody Resena resena)
    {
        return resenaService.guardar(resena);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Resena> actualizar(@PathVariable Long id, @RequestBody Resena resena)
    {
        return resenaService.buscarPorId(id)
                .map(existente -> {
                    resena.setId(id);
                    return ResponseEntity.ok(resenaService.guardar(resena));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/aprobar")
    public ResponseEntity<Resena> aprobar(@PathVariable Long id)
    {
        return resenaService.aprobar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/rechazar")
    public ResponseEntity<Resena> rechazar(@PathVariable Long id)
    {
        return resenaService.rechazar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        if (resenaService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        resenaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
