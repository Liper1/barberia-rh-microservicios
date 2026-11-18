package com.barberia.service_citas.controller;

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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.Map;
import com.barberia.service_citas.model.Cita;
import com.barberia.service_citas.service.CitaService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/citas")
@Tag(name = "Citas", description = "Agendamiento de citas de la barbería")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class CitaController
{
    @Autowired
    private CitaService citaService;

    @Autowired
    private HttpServletRequest request;

    @GetMapping
    @Operation(summary = "Listar todas las citas")
    public CollectionModel<EntityModel<Cita>> listar()
    {
        Long clienteId = clienteDeSesion();
        List<EntityModel<Cita>> citas = citaService.listarTodas().stream()
                .filter(c -> clienteId == null || clienteId.equals(c.getClienteId()))
                .map(c -> EntityModel.of(c,
                        linkTo(methodOn(CitaController.class).buscarPorId(c.getId())).withSelfRel(),
                        linkTo(methodOn(CitaController.class).listar()).withRel("citas")))
                .collect(Collectors.toList());
        return CollectionModel.of(citas, linkTo(methodOn(CitaController.class).listar()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cita por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cita encontrada"),
        @ApiResponse(responseCode = "404", description = "Cita no encontrada")
    })
    public EntityModel<Cita> buscarPorId(@NonNull @PathVariable Long id)
    {
        Cita cita = citaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + id));
        Long clienteId = clienteDeSesion();
        if (clienteId != null && !clienteId.equals(cita.getClienteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta cita no es tuya");
        }
        return EntityModel.of(cita,
                linkTo(methodOn(CitaController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(CitaController.class).listar()).withRel("todas-las-citas"),
                linkTo(methodOn(CitaController.class).eliminar(id)).withRel("eliminar"));
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Citas de un cliente")
    public List<Cita> buscarPorCliente(@PathVariable Long clienteId)
    {
        return citaService.buscarPorCliente(clienteId);
    }

    @GetMapping("/barbero/{barberoId}")
    @Operation(summary = "Citas de un barbero")
    public List<Cita> buscarPorBarbero(@PathVariable Long barberoId)
    {
        return citaService.buscarPorBarbero(barberoId);
    }

    @GetMapping("/estado/{estadoId}")
    @Operation(summary = "Citas por estado")
    public List<Cita> buscarPorEstado(@PathVariable Long estadoId)
    {
        return citaService.buscarPorEstado(estadoId);
    }

    @PostMapping
    @Operation(summary = "Crear cita (genera recordatorio automático 24h antes)")
    public ResponseEntity<EntityModel<Cita>> crear(@NonNull @RequestBody Cita cita)
    {
        Long clienteId = clienteDeSesion();
        if (clienteId != null) cita.setClienteId(clienteId);
        if (cita.getClienteId() == null || cita.getBarberoId() == null || cita.getServicioId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "clienteId, barberoId, servicioId y fechaHora son obligatorios");
        }
        Cita nueva = citaService.crear(cita);
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(nueva,
                linkTo(methodOn(CitaController.class).buscarPorId(nueva.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cita")
    public ResponseEntity<EntityModel<Cita>> actualizar(@PathVariable Long id, @Valid @RequestBody Cita cita)
    {
        return citaService.buscarPorId(id)
                .map(existente -> {
                    cita.setId(id);
                    Cita actualizada = citaService.guardar(cita);
                    return ResponseEntity.ok(EntityModel.of(actualizada,
                            linkTo(methodOn(CitaController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado/{estadoId}")
    @Operation(summary = "Cambiar estado de cita")
    public ResponseEntity<Cita> cambiarEstado(@PathVariable Long id, @PathVariable Long estadoId)
    {
        return citaService.cambiarEstado(id, estadoId)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cita")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (citaService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        citaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ocupadas")
    public List<Map<String, String>> ocupadas(@RequestParam Long barberoId, @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate fecha)
    {
        return citaService.ocupadas(barberoId, fecha);
    }

    private Long clienteDeSesion()
    {
        String valor = request.getHeader("X-Cliente-Id");
        return valor == null || valor.isBlank() ? null : Long.valueOf(valor);
    }
}
