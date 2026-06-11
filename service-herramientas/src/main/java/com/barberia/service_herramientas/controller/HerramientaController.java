package com.barberia.service_herramientas.controller;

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
import com.barberia.service_herramientas.model.Herramienta;
import com.barberia.service_herramientas.service.HerramientaService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/herramientas")
@Tag(name = "Herramientas", description = "Gestión de herramientas del local")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class HerramientaController
{
    @Autowired
    private HerramientaService herramientaService;

    @GetMapping
    @Operation(summary = "Listar todas las herramientas")
    public CollectionModel<EntityModel<Herramienta>> listar()
    {
        List<EntityModel<Herramienta>> herramientas = herramientaService.listarTodas().stream()
                .map(h -> EntityModel.of(h,
                        linkTo(methodOn(HerramientaController.class).buscarPorId(h.getId())).withSelfRel(),
                        linkTo(methodOn(HerramientaController.class).listar()).withRel("herramientas")))
                .collect(Collectors.toList());
        return CollectionModel.of(herramientas, linkTo(methodOn(HerramientaController.class).listar()).withSelfRel());
    }

    @GetMapping("/activas")
    @Operation(summary = "Listar herramientas activas")
    public List<Herramienta> listarActivas() { return herramientaService.listarActivas(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar herramienta por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Herramienta encontrada"),
        @ApiResponse(responseCode = "404", description = "Herramienta no encontrada")
    })
    public EntityModel<Herramienta> buscarPorId(@NonNull @PathVariable Long id)
    {
        Herramienta h = herramientaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Herramienta no encontrada con ID: " + id));
        return EntityModel.of(h,
                linkTo(methodOn(HerramientaController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(HerramientaController.class).listar()).withRel("todas-las-herramientas"),
                linkTo(methodOn(HerramientaController.class).eliminar(id)).withRel("eliminar"));
    }

    @PostMapping
    @Operation(summary = "Crear herramienta")
    public ResponseEntity<EntityModel<Herramienta>> crear(@NonNull @Valid @RequestBody Herramienta herramienta)
    {
        Herramienta nueva = herramientaService.guardar(herramienta);
        return ResponseEntity.ok(EntityModel.of(nueva,
                linkTo(methodOn(HerramientaController.class).buscarPorId(nueva.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar herramienta")
    public ResponseEntity<EntityModel<Herramienta>> actualizar(@PathVariable Long id, @Valid @RequestBody Herramienta herramienta)
    {
        return herramientaService.buscarPorId(id)
                .map(existente -> {
                    herramienta.setId(id);
                    return ResponseEntity.ok(EntityModel.of(herramientaService.guardar(herramienta),
                            linkTo(methodOn(HerramientaController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar herramienta")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (herramientaService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        herramientaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
