package com.barberia.service_barberos.controller;

import java.util.List;
import java.util.stream.Collectors;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_barberos.model.Barbero;
import com.barberia.service_barberos.model.HorarioBarbero;
import com.barberia.service_barberos.service.BarberoService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/barberos")
@Tag(name = "Barberos", description = "Gestión de barberos, horarios y especialidades")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class BarberoController
{
    @Autowired
    private BarberoService barberoService;

    @GetMapping
    @Operation(summary = "Listar todos los barberos")
    public CollectionModel<EntityModel<Barbero>> listar()
    {
        List<EntityModel<Barbero>> barberos = barberoService.listarTodos().stream()
                .map(b -> EntityModel.of(b,
                        linkTo(methodOn(BarberoController.class).buscarPorId(b.getId())).withSelfRel(),
                        linkTo(methodOn(BarberoController.class).listar()).withRel("barberos")))
                .collect(Collectors.toList());
        return CollectionModel.of(barberos, linkTo(methodOn(BarberoController.class).listar()).withSelfRel());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar barberos activos")
    public List<Barbero> listarActivos() { return barberoService.listarActivos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar barbero por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Barbero encontrado"),
        @ApiResponse(responseCode = "404", description = "Barbero no encontrado")
    })
    public EntityModel<Barbero> buscarPorId(@NonNull @PathVariable Long id)
    {
        Barbero barbero = barberoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Barbero no encontrado con ID: " + id));
        return EntityModel.of(barbero,
                linkTo(methodOn(BarberoController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(BarberoController.class).listar()).withRel("todos-los-barberos"),
                linkTo(methodOn(BarberoController.class).eliminar(id)).withRel("eliminar"));
    }

    @PostMapping
    @Operation(summary = "Crear barbero")
    public ResponseEntity<EntityModel<Barbero>> crear(@NonNull @Valid @RequestBody Barbero barbero)
    {
        Barbero nuevo = barberoService.guardar(barbero);
        return ResponseEntity.ok(EntityModel.of(nuevo,
                linkTo(methodOn(BarberoController.class).buscarPorId(nuevo.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar barbero")
    public ResponseEntity<EntityModel<Barbero>> actualizar(@PathVariable Long id, @Valid @RequestBody Barbero barbero)
    {
        return barberoService.buscarPorId(id)
                .map(existente -> {
                    barbero.setId(id);
                    Barbero actualizado = barberoService.guardar(barbero);
                    return ResponseEntity.ok(EntityModel.of(actualizado,
                            linkTo(methodOn(BarberoController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar barbero")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (barberoService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        barberoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/horarios")
    @Operation(summary = "Ver horarios del barbero")
    public ResponseEntity<List<HorarioBarbero>> listarHorarios(@PathVariable Long id)
    {
        if (barberoService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(barberoService.listarHorariosPorBarbero(id));
    }

    @PostMapping("/{id}/horarios")
    @Operation(summary = "Agregar horario al barbero")
    public ResponseEntity<HorarioBarbero> agregarHorario(@PathVariable Long id, @Valid @RequestBody HorarioBarbero horario)
    {
        return ResponseEntity.ok(barberoService.guardarHorario(id, horario));
    }

    @DeleteMapping("/horarios/{horarioId}")
    @Operation(summary = "Eliminar horario")
    public ResponseEntity<Void> eliminarHorario(@PathVariable Long horarioId)
    {
        barberoService.eliminarHorario(horarioId);
        return ResponseEntity.noContent().build();
    }
}
