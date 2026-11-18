package com.barberia.service_pagos.controller;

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
import com.barberia.service_pagos.model.Pago;
import com.barberia.service_pagos.service.PagoService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/pagos")
@Tag(name = "Pagos", description = "Gestión de pagos asociados a citas")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class PagoController
{
    @Autowired
    private PagoService pagoService;

    @Autowired
    private HttpServletRequest request;

    @GetMapping
    @Operation(summary = "Listar todos los pagos")
    public CollectionModel<EntityModel<Pago>> listar()
    {
        Long clienteId = clienteDeSesion();
        List<EntityModel<Pago>> pagos = pagoService.listarTodos().stream()
                .filter(p -> pagoService.esDelCliente(p, clienteId))
                .map(p -> EntityModel.of(p,
                        linkTo(methodOn(PagoController.class).buscarPorId(p.getId())).withSelfRel(),
                        linkTo(methodOn(PagoController.class).listar()).withRel("pagos")))
                .collect(Collectors.toList());
        return CollectionModel.of(pagos, linkTo(methodOn(PagoController.class).listar()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pago por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pago encontrado"),
        @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    public EntityModel<Pago> buscarPorId(@NonNull @PathVariable Long id)
    {
        Pago pago = pagoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));
        if (!pagoService.esDelCliente(pago, clienteDeSesion())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Este pago no es tuyo");
        }
        return EntityModel.of(pago,
                linkTo(methodOn(PagoController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(PagoController.class).listar()).withRel("todos-los-pagos"),
                linkTo(methodOn(PagoController.class).eliminar(id)).withRel("eliminar"));
    }

    @GetMapping("/cita/{citaId}")
    @Operation(summary = "Pagos de una cita")
    public List<Pago> buscarPorCita(@PathVariable Long citaId)
    {
        Long clienteId = clienteDeSesion();
        return pagoService.buscarPorCita(citaId).stream()
                .filter(p -> pagoService.esDelCliente(p, clienteId))
                .collect(Collectors.toList());
    }

    @GetMapping("/estado/{estadoId}")
    @Operation(summary = "Pagos por estado")
    public List<Pago> buscarPorEstado(@PathVariable Long estadoId)
    {
        return pagoService.buscarPorEstado(estadoId);
    }

    @PostMapping
    @Operation(summary = "Registrar pago")
    public ResponseEntity<EntityModel<Pago>> crear(@NonNull @RequestBody Pago pago)
    {
        Pago nuevo = pagoService.pagar(pago, clienteDeSesion());
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(nuevo,
                linkTo(methodOn(PagoController.class).buscarPorId(nuevo.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar pago")
    public ResponseEntity<EntityModel<Pago>> actualizar(@PathVariable Long id, @Valid @RequestBody Pago pago)
    {
        return pagoService.buscarPorId(id)
                .map(existente -> {
                    pago.setId(id);
                    return ResponseEntity.ok(EntityModel.of(pagoService.guardar(pago),
                            linkTo(methodOn(PagoController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado/{estadoId}")
    @Operation(summary = "Cambiar estado del pago")
    public ResponseEntity<Pago> cambiarEstado(@PathVariable Long id, @PathVariable Long estadoId)
    {
        return pagoService.cambiarEstado(id, estadoId)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar pago")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (pagoService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        pagoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Long clienteDeSesion()
    {
        String valor = request.getHeader("X-Cliente-Id");
        return valor == null || valor.isBlank() ? null : Long.valueOf(valor);
    }
}
