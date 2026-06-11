package com.barberia.service_resenas.controller;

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
import com.barberia.service_resenas.model.Resena;
import com.barberia.service_resenas.service.ResenaService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/resenas")
@Tag(name = "Reseñas", description = "Gestión de reseñas de clientes")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class ResenaController
{
    @Autowired
    private ResenaService resenaService;

    @GetMapping
    @Operation(summary = "Listar todas las reseñas")
    public CollectionModel<EntityModel<Resena>> listar()
    {
        List<EntityModel<Resena>> resenas = resenaService.listarTodas().stream()
                .map(r -> EntityModel.of(r,
                        linkTo(methodOn(ResenaController.class).buscarPorId(r.getId())).withSelfRel(),
                        linkTo(methodOn(ResenaController.class).listar()).withRel("resenas")))
                .collect(Collectors.toList());
        return CollectionModel.of(resenas, linkTo(methodOn(ResenaController.class).listar()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar reseña por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reseña encontrada"),
        @ApiResponse(responseCode = "404", description = "Reseña no encontrada")
    })
    public EntityModel<Resena> buscarPorId(@NonNull @PathVariable Long id)
    {
        Resena r = resenaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Reseña no encontrada con ID: " + id));
        return EntityModel.of(r,
                linkTo(methodOn(ResenaController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(ResenaController.class).listar()).withRel("todas-las-resenas"),
                linkTo(methodOn(ResenaController.class).eliminar(id)).withRel("eliminar"));
    }

    @GetMapping("/barbero/{barberoId}")
    @Operation(summary = "Reseñas de un barbero")
    public List<Resena> buscarPorBarbero(@PathVariable Long barberoId)
    {
        return resenaService.buscarPorBarbero(barberoId);
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Reseñas de un cliente")
    public List<Resena> buscarPorCliente(@PathVariable Long clienteId)
    {
        return resenaService.buscarPorCliente(clienteId);
    }

    @GetMapping("/aprobadas")
    @Operation(summary = "Reseñas aprobadas")
    public List<Resena> listarAprobadas() { return resenaService.listarAprobadas(); }

    @PostMapping
    @Operation(summary = "Crear reseña")
    public ResponseEntity<EntityModel<Resena>> crear(@NonNull @Valid @RequestBody Resena resena)
    {
        Resena nueva = resenaService.guardar(resena);
        return ResponseEntity.ok(EntityModel.of(nueva,
                linkTo(methodOn(ResenaController.class).buscarPorId(nueva.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar reseña")
    public ResponseEntity<EntityModel<Resena>> actualizar(@PathVariable Long id, @Valid @RequestBody Resena resena)
    {
        return resenaService.buscarPorId(id)
                .map(existente -> {
                    resena.setId(id);
                    return ResponseEntity.ok(EntityModel.of(resenaService.guardar(resena),
                            linkTo(methodOn(ResenaController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/aprobar")
    @Operation(summary = "Aprobar reseña")
    public ResponseEntity<EntityModel<Resena>> aprobar(@NonNull @PathVariable Long id)
    {
        return resenaService.aprobar(id)
                .map(r -> ResponseEntity.ok(EntityModel.of(r,
                        linkTo(methodOn(ResenaController.class).buscarPorId(id)).withSelfRel())))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/rechazar")
    @Operation(summary = "Rechazar reseña")
    public ResponseEntity<EntityModel<Resena>> rechazar(@NonNull @PathVariable Long id)
    {
        return resenaService.rechazar(id)
                .map(r -> ResponseEntity.ok(EntityModel.of(r,
                        linkTo(methodOn(ResenaController.class).buscarPorId(id)).withSelfRel())))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar reseña")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (resenaService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        resenaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
