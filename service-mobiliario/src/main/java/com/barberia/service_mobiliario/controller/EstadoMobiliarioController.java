package com.barberia.service_mobiliario.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_mobiliario.model.EstadoMobiliario;
import com.barberia.service_mobiliario.service.MobiliarioService;

@RestController
@RequestMapping("/mobiliario/estados")
public class EstadoMobiliarioController
{
    @Autowired
    private MobiliarioService mobiliarioService;

    @GetMapping
    public List<EstadoMobiliario> listar()
    {
        return mobiliarioService.listarEstados();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoMobiliario> buscarPorId(@PathVariable Long id)
    {
        return mobiliarioService.buscarEstadoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public EstadoMobiliario crear(@RequestBody EstadoMobiliario estado)
    {
        return mobiliarioService.guardarEstado(estado);
    }
}
