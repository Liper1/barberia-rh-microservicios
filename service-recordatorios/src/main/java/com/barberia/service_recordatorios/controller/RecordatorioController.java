package com.barberia.service_recordatorios.controller;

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
import com.barberia.service_recordatorios.model.Recordatorio;
import com.barberia.service_recordatorios.service.RecordatorioService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/recordatorios")
@Tag(name = "Recordatorios", description = "Gestión de recordatorios de citas (se crean automáticamente al agendar)")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class RecordatorioController
{
    @Autowired
    private RecordatorioService recordatorioService;

    @GetMapping
    @Operation(summary = "Listar todos los recordatorios")
    public CollectionModel<EntityModel<Recordatorio>> listar()
    {
        List<EntityModel<Recordatorio>> recordatorios = recordatorioService.listarTodos().stream()
                .map(r -> EntityModel.of(r,
                        linkTo(methodOn(RecordatorioController.class).buscarPorId(r.getId())).withSelfRel(),
                        linkTo(methodOn(RecordatorioController.class).listar()).withRel("recordatorios")))
                .collect(Collectors.toList());
        return CollectionModel.of(recordatorios, linkTo(methodOn(RecordatorioController.class).listar()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar recordatorio por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Recordatorio encontrado"),
        @ApiResponse(responseCode = "404", description = "Recordatorio no encontrado")
    })
    public EntityModel<Recordatorio> buscarPorId(@NonNull @PathVariable Long id)
    {
        Recordatorio r = recordatorioService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Recordatorio no encontrado con ID: " + id));
        return EntityModel.of(r,
                linkTo(methodOn(RecordatorioController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(RecordatorioController.class).listar()).withRel("todos-los-recordatorios"),
                linkTo(methodOn(RecordatorioController.class).eliminar(id)).withRel("eliminar"));
    }

    @GetMapping("/cita/{citaId}")
    @Operation(summary = "Recordatorios de una cita")
    public List<Recordatorio> buscarPorCita(@PathVariable Long citaId)
    {
        return recordatorioService.buscarPorCita(citaId);
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Recordatorios de un cliente")
    public List<Recordatorio> buscarPorCliente(@PathVariable Long clienteId)
    {
        return recordatorioService.buscarPorCliente(clienteId);
    }

    @GetMapping("/pendientes")
    @Operation(summary = "Recordatorios pendientes de envío")
    public List<Recordatorio> listarPendientes()
    {
        return recordatorioService.listarPendientes();
    }

    @PostMapping
    @Operation(summary = "Crear recordatorio")
    public ResponseEntity<EntityModel<Recordatorio>> crear(@NonNull @Valid @RequestBody Recordatorio recordatorio)
    {
        Recordatorio nuevo = recordatorioService.guardar(recordatorio);
        return ResponseEntity.ok(EntityModel.of(nuevo,
                linkTo(methodOn(RecordatorioController.class).buscarPorId(nuevo.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar recordatorio")
    public ResponseEntity<EntityModel<Recordatorio>> actualizar(@PathVariable Long id, @Valid @RequestBody Recordatorio recordatorio)
    {
        return recordatorioService.buscarPorId(id)
                .map(existente -> {
                    recordatorio.setId(id);
                    return ResponseEntity.ok(EntityModel.of(recordatorioService.guardar(recordatorio),
                            linkTo(methodOn(RecordatorioController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/marcar-enviado")
    @Operation(summary = "Marcar recordatorio como enviado")
    public ResponseEntity<EntityModel<Recordatorio>> marcarEnviado(@NonNull @PathVariable Long id)
    {
        return recordatorioService.marcarEnviado(id)
                .map(r -> ResponseEntity.ok(EntityModel.of(r,
                        linkTo(methodOn(RecordatorioController.class).buscarPorId(id)).withSelfRel())))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar recordatorio")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (recordatorioService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        recordatorioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
