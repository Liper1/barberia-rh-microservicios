package com.barberia.service_mobiliario.controller;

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
import com.barberia.service_mobiliario.model.Mobiliario;
import com.barberia.service_mobiliario.service.MobiliarioService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/mobiliario")
@Tag(name = "Mobiliario", description = "Gestión del mobiliario del local")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class MobiliarioController
{
    @Autowired
    private MobiliarioService mobiliarioService;

    @GetMapping
    @Operation(summary = "Listar todo el mobiliario")
    public CollectionModel<EntityModel<Mobiliario>> listar()
    {
        List<EntityModel<Mobiliario>> mobiliarios = mobiliarioService.listarTodos().stream()
                .map(m -> EntityModel.of(m,
                        linkTo(methodOn(MobiliarioController.class).buscarPorId(m.getId())).withSelfRel(),
                        linkTo(methodOn(MobiliarioController.class).listar()).withRel("mobiliario")))
                .collect(Collectors.toList());
        return CollectionModel.of(mobiliarios, linkTo(methodOn(MobiliarioController.class).listar()).withSelfRel());
    }

    @GetMapping("/activo")
    @Operation(summary = "Listar mobiliario activo")
    public List<Mobiliario> listarActivos() { return mobiliarioService.listarActivos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar mobiliario por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Mobiliario encontrado"),
        @ApiResponse(responseCode = "404", description = "Mobiliario no encontrado")
    })
    public EntityModel<Mobiliario> buscarPorId(@NonNull @PathVariable Long id)
    {
        Mobiliario m = mobiliarioService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Mobiliario no encontrado con ID: " + id));
        return EntityModel.of(m,
                linkTo(methodOn(MobiliarioController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(MobiliarioController.class).listar()).withRel("todo-el-mobiliario"),
                linkTo(methodOn(MobiliarioController.class).eliminar(id)).withRel("eliminar"));
    }

    @PostMapping
    @Operation(summary = "Crear mobiliario")
    public ResponseEntity<EntityModel<Mobiliario>> crear(@NonNull @Valid @RequestBody Mobiliario mobiliario)
    {
        Mobiliario nuevo = mobiliarioService.guardar(mobiliario);
        return ResponseEntity.ok(EntityModel.of(nuevo,
                linkTo(methodOn(MobiliarioController.class).buscarPorId(nuevo.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar mobiliario")
    public ResponseEntity<EntityModel<Mobiliario>> actualizar(@PathVariable Long id, @Valid @RequestBody Mobiliario mobiliario)
    {
        return mobiliarioService.buscarPorId(id)
                .map(existente -> {
                    mobiliario.setId(id);
                    return ResponseEntity.ok(EntityModel.of(mobiliarioService.guardar(mobiliario),
                            linkTo(methodOn(MobiliarioController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mobiliario")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (mobiliarioService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        mobiliarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
