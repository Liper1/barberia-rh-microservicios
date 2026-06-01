package com.barberia.service_recordatorios.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_recordatorios.model.Recordatorio;
import com.barberia.service_recordatorios.service.RecordatorioService;

@RestController
@RequestMapping("/recordatorios")
public class RecordatorioController
{
    @Autowired
    private RecordatorioService recordatorioService;

    @GetMapping
    public List<Recordatorio> listar()
    {
        return recordatorioService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recordatorio> buscarPorId(@PathVariable Long id)
    {
        return recordatorioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cita/{citaId}")
    public List<Recordatorio> buscarPorCita(@PathVariable Long citaId)
    {
        return recordatorioService.buscarPorCita(citaId);
    }

    @GetMapping("/cliente/{clienteId}")
    public List<Recordatorio> buscarPorCliente(@PathVariable Long clienteId)
    {
        return recordatorioService.buscarPorCliente(clienteId);
    }

    @GetMapping("/pendientes")
    public List<Recordatorio> listarPendientes()
    {
        return recordatorioService.listarPendientes();
    }

    @PostMapping
    public Recordatorio crear(@RequestBody Recordatorio recordatorio)
    {
        return recordatorioService.guardar(recordatorio);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Recordatorio> actualizar(@PathVariable Long id, @RequestBody Recordatorio recordatorio)
    {
        return recordatorioService.buscarPorId(id)
                .map(existente -> {
                    recordatorio.setId(id);
                    return ResponseEntity.ok(recordatorioService.guardar(recordatorio));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/marcar-enviado")
    public ResponseEntity<Recordatorio> marcarEnviado(@PathVariable Long id)
    {
        return recordatorioService.marcarEnviado(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        if (recordatorioService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        recordatorioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
