package com.barberia.service_citas.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_citas.model.EstadoCita;
import com.barberia.service_citas.service.CitaService;

@RestController
@RequestMapping("/citas/estados")
public class EstadoCitaController
{
    @Autowired
    private CitaService citaService;

    @GetMapping
    public List<EstadoCita> listar()
    {
        return citaService.listarEstados();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoCita> buscarPorId(@PathVariable Long id)
    {
        return citaService.buscarEstadoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public EstadoCita crear(@RequestBody EstadoCita estado)
    {
        return citaService.guardarEstado(estado);
    }
}
