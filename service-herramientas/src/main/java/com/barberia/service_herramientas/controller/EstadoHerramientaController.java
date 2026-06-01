package com.barberia.service_herramientas.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_herramientas.model.EstadoHerramienta;
import com.barberia.service_herramientas.service.HerramientaService;

@RestController
@RequestMapping("/herramientas/estados")
public class EstadoHerramientaController
{
    @Autowired
    private HerramientaService herramientaService;

    @GetMapping
    public List<EstadoHerramienta> listar()
    {
        return herramientaService.listarEstados();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoHerramienta> buscarPorId(@PathVariable Long id)
    {
        return herramientaService.buscarEstadoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public EstadoHerramienta crear(@RequestBody EstadoHerramienta estado)
    {
        return herramientaService.guardarEstado(estado);
    }
}
