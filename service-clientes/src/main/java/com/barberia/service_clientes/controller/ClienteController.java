package com.barberia.service_clientes.controller;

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
import com.barberia.service_clientes.model.Cliente;
import com.barberia.service_clientes.service.ClienteService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes", description = "Gestión de clientes de la barbería")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class ClienteController
{
    @Autowired
    private ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Listar todos los clientes")
    public CollectionModel<EntityModel<Cliente>> listar()
    {
        List<EntityModel<Cliente>> clientes = clienteService.listarTodos().stream()
                .map(c -> EntityModel.of(c,
                        linkTo(methodOn(ClienteController.class).buscarPorId(c.getId())).withSelfRel(),
                        linkTo(methodOn(ClienteController.class).listar()).withRel("clientes")))
                .collect(Collectors.toList());
        return CollectionModel.of(clientes, linkTo(methodOn(ClienteController.class).listar()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cliente por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    public EntityModel<Cliente> buscarPorId(@NonNull @PathVariable Long id)
    {
        Cliente cliente = clienteService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
        return EntityModel.of(cliente,
                linkTo(methodOn(ClienteController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(ClienteController.class).listar()).withRel("todos-los-clientes"),
                linkTo(methodOn(ClienteController.class).eliminar(id)).withRel("eliminar"));
    }

    @GetMapping("/buscar")
    public ResponseEntity<Cliente> buscarPorEmail(@RequestParam String email)
    {
        return clienteService.buscarPorEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/rut/{rut}")
    @Operation(summary = "Buscar cliente por RUT")
    public ResponseEntity<Cliente> buscarPorRut(@PathVariable String rut)
    {
        return clienteService.buscarPorRut(rut)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear nuevo cliente")
    public ResponseEntity<EntityModel<Cliente>> crear(@NonNull @Valid @RequestBody Cliente cliente)
    {
        Cliente nuevo = clienteService.guardar(cliente);
        return ResponseEntity.ok(EntityModel.of(nuevo,
                linkTo(methodOn(ClienteController.class).buscarPorId(nuevo.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cliente")
    public ResponseEntity<EntityModel<Cliente>> actualizar(@PathVariable Long id, @Valid @RequestBody Cliente cliente)
    {
        return clienteService.buscarPorId(id)
                .map(existente -> {
                    cliente.setId(id);
                    Cliente actualizado = clienteService.guardar(cliente);
                    return ResponseEntity.ok(EntityModel.of(actualizado,
                            linkTo(methodOn(ClienteController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cliente")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (clienteService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
