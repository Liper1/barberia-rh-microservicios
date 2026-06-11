package com.barberia.service_servicios.controller;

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
import com.barberia.service_servicios.model.Servicio;
import com.barberia.service_servicios.service.ServicioService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/servicios")
@Tag(name = "Servicios", description = "Catálogo de servicios de la barbería")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class ServicioController
{
    @Autowired
    private ServicioService servicioService;

    @GetMapping
    @Operation(summary = "Listar todos los servicios")
    public CollectionModel<EntityModel<Servicio>> listar()
    {
        List<EntityModel<Servicio>> servicios = servicioService.listarTodos().stream()
                .map(s -> EntityModel.of(s,
                        linkTo(methodOn(ServicioController.class).buscarPorId(s.getId())).withSelfRel(),
                        linkTo(methodOn(ServicioController.class).listar()).withRel("servicios")))
                .collect(Collectors.toList());
        return CollectionModel.of(servicios, linkTo(methodOn(ServicioController.class).listar()).withSelfRel());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar servicios activos")
    public List<Servicio> listarActivos() { return servicioService.listarActivos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar servicio por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Servicio encontrado"),
        @ApiResponse(responseCode = "404", description = "Servicio no encontrado")
    })
    public EntityModel<Servicio> buscarPorId(@NonNull @PathVariable Long id)
    {
        Servicio servicio = servicioService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));
        return EntityModel.of(servicio,
                linkTo(methodOn(ServicioController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(ServicioController.class).listar()).withRel("todos-los-servicios"),
                linkTo(methodOn(ServicioController.class).eliminar(id)).withRel("eliminar"));
    }

    @PostMapping
    @Operation(summary = "Crear servicio")
    public ResponseEntity<EntityModel<Servicio>> crear(@NonNull @Valid @RequestBody Servicio servicio)
    {
        Servicio nuevo = servicioService.guardar(servicio);
        return ResponseEntity.ok(EntityModel.of(nuevo,
                linkTo(methodOn(ServicioController.class).buscarPorId(nuevo.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar servicio")
    public ResponseEntity<EntityModel<Servicio>> actualizar(@PathVariable Long id, @Valid @RequestBody Servicio servicio)
    {
        return servicioService.buscarPorId(id)
                .map(existente -> {
                    servicio.setId(id);
                    return ResponseEntity.ok(EntityModel.of(servicioService.guardar(servicio),
                            linkTo(methodOn(ServicioController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar servicio")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (servicioService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        servicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
