package com.barberia.service_servicios.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_servicios.model.CategoriaServicio;
import com.barberia.service_servicios.service.ServicioService;

@RestController
@RequestMapping("/servicios/categorias")
public class CategoriaServicioController
{
    @Autowired
    private ServicioService servicioService;

    @GetMapping
    public List<CategoriaServicio> listar()
    {
        return servicioService.listarCategorias();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaServicio> buscarPorId(@PathVariable Long id)
    {
        return servicioService.buscarCategoriaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CategoriaServicio crear(@RequestBody CategoriaServicio categoria)
    {
        return servicioService.guardarCategoria(categoria);
    }
}
