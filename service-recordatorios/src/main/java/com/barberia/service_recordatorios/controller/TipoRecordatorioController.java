package com.barberia.service_recordatorios.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_recordatorios.model.TipoRecordatorio;
import com.barberia.service_recordatorios.service.RecordatorioService;

@RestController
@RequestMapping("/recordatorios/tipos")
public class TipoRecordatorioController
{
    @Autowired
    private RecordatorioService recordatorioService;

    @GetMapping
    public List<TipoRecordatorio> listar()
    {
        return recordatorioService.listarTipos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoRecordatorio> buscarPorId(@PathVariable Long id)
    {
        return recordatorioService.buscarTipoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public TipoRecordatorio crear(@RequestBody TipoRecordatorio tipo)
    {
        return recordatorioService.guardarTipo(tipo);
    }
}
