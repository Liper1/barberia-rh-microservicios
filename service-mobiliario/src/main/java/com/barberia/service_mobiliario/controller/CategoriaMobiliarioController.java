package com.barberia.service_mobiliario.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_mobiliario.model.CategoriaMobiliario;
import com.barberia.service_mobiliario.service.MobiliarioService;

@RestController
@RequestMapping("/mobiliario/categorias")
public class CategoriaMobiliarioController
{
    @Autowired
    private MobiliarioService mobiliarioService;

    @GetMapping
    public List<CategoriaMobiliario> listar()
    {
        return mobiliarioService.listarCategorias();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaMobiliario> buscarPorId(@PathVariable Long id)
    {
        return mobiliarioService.buscarCategoriaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CategoriaMobiliario crear(@RequestBody CategoriaMobiliario categoria)
    {
        return mobiliarioService.guardarCategoria(categoria);
    }
}
