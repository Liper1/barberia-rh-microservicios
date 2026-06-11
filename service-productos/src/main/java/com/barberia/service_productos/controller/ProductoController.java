package com.barberia.service_productos.controller;

import java.util.List;
import java.util.stream.Collectors;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import com.barberia.service_productos.model.Producto;
import com.barberia.service_productos.service.ProductoService;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/productos")
@Tag(name = "Productos", description = "Gestión de productos de venta")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que Swagger lo llame desde cualquier puerto y desde cualquier computador
public class ProductoController
{
    @Autowired
    private ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar todos los productos")
    public CollectionModel<EntityModel<Producto>> listar()
    {
        List<EntityModel<Producto>> productos = productoService.listarTodos().stream()
                .map(p -> EntityModel.of(p,
                        linkTo(methodOn(ProductoController.class).buscarPorId(p.getId())).withSelfRel(),
                        linkTo(methodOn(ProductoController.class).listar()).withRel("productos")))
                .collect(Collectors.toList());
        return CollectionModel.of(productos, linkTo(methodOn(ProductoController.class).listar()).withSelfRel());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar productos activos")
    public List<Producto> listarActivos() { return productoService.listarActivos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar producto por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public EntityModel<Producto> buscarPorId(@NonNull @PathVariable Long id)
    {
        Producto p = productoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        return EntityModel.of(p,
                linkTo(methodOn(ProductoController.class).buscarPorId(id)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listar()).withRel("todos-los-productos"),
                linkTo(methodOn(ProductoController.class).eliminar(id)).withRel("eliminar"));
    }

    @PostMapping
    @Operation(summary = "Crear producto")
    public ResponseEntity<EntityModel<Producto>> crear(@NonNull @Valid @RequestBody Producto producto)
    {
        Producto nuevo = productoService.guardar(producto);
        return ResponseEntity.ok(EntityModel.of(nuevo,
                linkTo(methodOn(ProductoController.class).buscarPorId(nuevo.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto")
    public ResponseEntity<EntityModel<Producto>> actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto)
    {
        return productoService.buscarPorId(id)
                .map(existente -> {
                    producto.setId(id);
                    return ResponseEntity.ok(EntityModel.of(productoService.guardar(producto),
                            linkTo(methodOn(ProductoController.class).buscarPorId(id)).withSelfRel()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id)
    {
        if (productoService.buscarPorId(id).isEmpty()) return ResponseEntity.notFound().build();
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
