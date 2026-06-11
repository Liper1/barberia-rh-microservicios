package com.barberia.service_clientes.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_clientes.model.TipoCliente;
import com.barberia.service_clientes.service.ClienteService;

@RestController
@RequestMapping("/clientes/tipos")
@Tag(name = "Tipos de Cliente", description = "Gestión de tipos de cliente")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class TipoClienteController
{
    @Autowired
    private ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Listar todos los tipos de cliente")
    public List<TipoCliente> listar() { return clienteService.listarTipos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tipo por ID")
    public ResponseEntity<TipoCliente> buscarPorId(@PathVariable Long id)
    {
        return clienteService.buscarTipoPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear tipo de cliente")
    public TipoCliente crear(@Valid @RequestBody TipoCliente tipo)
    {
        return clienteService.guardarTipo(tipo);
    }
}
