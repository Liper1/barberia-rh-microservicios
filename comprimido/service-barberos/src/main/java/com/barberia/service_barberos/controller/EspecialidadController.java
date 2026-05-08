package com.barberia.service_barberos.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_barberos.model.Especialidad;
import com.barberia.service_barberos.service.BarberoService;

@RestController
@RequestMapping("/barberos/especialidades")
public class EspecialidadController
{
    @Autowired
    private BarberoService barberoService;

    @GetMapping
    public List<Especialidad> listar()
    {
        return barberoService.listarEspecialidades();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Especialidad> buscarPorId(@PathVariable Long id)
    {
        return barberoService.buscarEspecialidadPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Especialidad crear(@RequestBody Especialidad especialidad)
    {
        return barberoService.guardarEspecialidad(especialidad);
    }
}
