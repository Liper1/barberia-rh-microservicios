package com.barberia.service_barberos.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_barberos.model.Especialidad;
import com.barberia.service_barberos.service.BarberoService;

@RestController
@RequestMapping("/barberos/especialidades")
@Tag(name = "Especialidades", description = "Gestión de especialidades de barberos")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class EspecialidadController
{
    @Autowired
    private BarberoService barberoService;

    @GetMapping
    @Operation(summary = "Listar especialidades")
    public List<Especialidad> listar() { return barberoService.listarEspecialidades(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar especialidad por ID")
    public ResponseEntity<Especialidad> buscarPorId(@PathVariable Long id)
    {
        return barberoService.buscarEspecialidadPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear especialidad")
    public Especialidad crear(@Valid @RequestBody Especialidad especialidad)
    {
        return barberoService.guardarEspecialidad(especialidad);
    }
}
