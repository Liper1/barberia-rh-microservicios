package com.barberia.service_clientes.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_clientes.model.TipoCliente;
import com.barberia.service_clientes.service.ClienteService;

@RestController
@RequestMapping("/clientes/tipos")
public class TipoClienteController
{
    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public List<TipoCliente> listar()
    {
        return clienteService.listarTipos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoCliente> buscarPorId(@PathVariable Long id)
    {
        return clienteService.buscarTipoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public TipoCliente crear(@RequestBody TipoCliente tipoCliente)
    {
        return clienteService.guardarTipo(tipoCliente);
    }
}
