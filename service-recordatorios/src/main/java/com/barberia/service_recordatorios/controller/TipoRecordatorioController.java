package com.barberia.service_recordatorios.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_recordatorios.model.TipoRecordatorio;
import com.barberia.service_recordatorios.service.RecordatorioService;

@RestController
@RequestMapping("/recordatorios/tipos")
@Tag(name = "Tipos de Recordatorio", description = "Gestión de tipos de recordatorio")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class TipoRecordatorioController
{
    @Autowired
    private RecordatorioService recordatorioService;

    @GetMapping
    @Operation(summary = "Listar tipos de recordatorio")
    public List<TipoRecordatorio> listar() { return recordatorioService.listarTipos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tipo por ID")
    public ResponseEntity<TipoRecordatorio> buscarPorId(@PathVariable Long id)
    {
        return recordatorioService.buscarTipoPorId(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear tipo de recordatorio")
    public TipoRecordatorio crear(@Valid @RequestBody TipoRecordatorio tipo)
    {
        return recordatorioService.guardarTipo(tipo);
    }
}
