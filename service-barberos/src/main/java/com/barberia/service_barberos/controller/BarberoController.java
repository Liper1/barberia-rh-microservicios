package com.barberia.service_barberos.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_barberos.model.Barbero;
import com.barberia.service_barberos.model.HorarioBarbero;
import com.barberia.service_barberos.service.BarberoService;

@RestController
@RequestMapping("/barberos")
public class BarberoController
{
    @Autowired
    private BarberoService barberoService;

    @GetMapping
    public List<Barbero> listar()
    {
        return barberoService.listarTodos();
    }

    @GetMapping("/activos")
    public List<Barbero> listarActivos()
    {
        return barberoService.listarActivos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Barbero> buscarPorId(@PathVariable Long id)
    {
        return barberoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Barbero crear(@RequestBody Barbero barbero)
    {
        return barberoService.guardar(barbero);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Barbero> actualizar(@PathVariable Long id, @RequestBody Barbero barbero)
    {
        return barberoService.buscarPorId(id)
                .map(existente -> {
                    barbero.setId(id);
                    return ResponseEntity.ok(barberoService.guardar(barbero));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        if (barberoService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        barberoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/horarios")
    public ResponseEntity<List<HorarioBarbero>> listarHorarios(@PathVariable Long id)
    {
        if (barberoService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(barberoService.listarHorariosPorBarbero(id));
    }

    @PostMapping("/{id}/horarios")
    public ResponseEntity<HorarioBarbero> agregarHorario(@PathVariable Long id, @RequestBody HorarioBarbero horario)
    {
        return ResponseEntity.ok(barberoService.guardarHorario(id, horario));
    }

    @DeleteMapping("/horarios/{horarioId}")
    public ResponseEntity<Void> eliminarHorario(@PathVariable Long horarioId)
    {
        barberoService.eliminarHorario(horarioId);
        return ResponseEntity.noContent().build();
    }
}
