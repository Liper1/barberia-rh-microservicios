package com.barberia.service_herramientas.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_herramientas.model.CategoriaHerramienta;
import com.barberia.service_herramientas.service.HerramientaService;

@RestController
@RequestMapping("/herramientas/categorias")
public class CategoriaHerramientaController
{
    @Autowired
    private HerramientaService herramientaService;

    @GetMapping
    public List<CategoriaHerramienta> listar()
    {
        return herramientaService.listarCategorias();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaHerramienta> buscarPorId(@PathVariable Long id)
    {
        return herramientaService.buscarCategoriaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CategoriaHerramienta crear(@RequestBody CategoriaHerramienta categoria)
    {
        return herramientaService.guardarCategoria(categoria);
    }
}
