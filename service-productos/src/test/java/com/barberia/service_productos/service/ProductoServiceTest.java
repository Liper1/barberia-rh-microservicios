package com.barberia.service_productos.service;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.barberia.service_productos.model.Producto;
import com.barberia.service_productos.repository.CategoriaProductoRepository;
import com.barberia.service_productos.repository.ProductoRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class ProductoServiceTest
{
    @Mock
    private ProductoRepository productoRepository; // Simulamos el repositorio

    @Mock
    private CategoriaProductoRepository categoriaProductoRepository; // Simulamos el repositorio de categorías

    @InjectMocks
    private ProductoService productoService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar un producto correctamente y activarlo por defecto")
    void guardarProductoTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Producto producto = new Producto();
        producto.setNombre("Cera para cabello");
        producto.setPrecio(new BigDecimal("8990"));
        producto.setStock(20);
        producto.setActivo(null); // El servicio debe activarlo por defecto

        // Simulamos que al guardar, el repositorio asigna el ID 1
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> {
            Producto p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Producto resultado = productoService.guardar(producto);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Cera para cabello", resultado.getNombre());
        assertEquals(20, resultado.getStock());
        assertTrue(resultado.getActivo(), "El producto debe quedar activo por defecto");
        verify(productoRepository, times(1)).save(producto);
    }

    @Test
    @DisplayName("Debería listar todos los productos")
    void listarTodosTest()
    {
        // --- 1. PREPARACIÓN ---
        Producto producto1 = new Producto();
        producto1.setNombre("Shampoo");
        Producto producto2 = new Producto();
        producto2.setNombre("Aceite para barba");

        when(productoRepository.findAll()).thenReturn(List.of(producto1, producto2));

        // --- 2. EJECUCIÓN ---
        List<Producto> resultado = productoService.listarTodos();

        // --- 3. VERIFICACIÓN ---
        assertEquals(2, resultado.size(), "Deben retornarse los 2 productos simulados");
        verify(productoRepository, times(1)).findAll();
    }
}
