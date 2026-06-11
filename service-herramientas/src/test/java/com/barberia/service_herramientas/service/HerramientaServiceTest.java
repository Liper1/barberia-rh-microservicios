package com.barberia.service_herramientas.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.barberia.service_herramientas.model.CategoriaHerramienta;
import com.barberia.service_herramientas.model.Herramienta;
import com.barberia.service_herramientas.repository.CategoriaHerramientaRepository;
import com.barberia.service_herramientas.repository.EstadoHerramientaRepository;
import com.barberia.service_herramientas.repository.HerramientaRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class HerramientaServiceTest
{
    @Mock
    private HerramientaRepository herramientaRepository; // Simulamos el repositorio

    @Mock
    private CategoriaHerramientaRepository categoriaHerramientaRepository; // Simulamos el repositorio de categorías

    @Mock
    private EstadoHerramientaRepository estadoHerramientaRepository; // Simulamos el repositorio de estados

    @InjectMocks
    private HerramientaService herramientaService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar una herramienta con su categoría y activarla por defecto")
    void guardarHerramientaTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        CategoriaHerramienta categoria = new CategoriaHerramienta();
        categoria.setId(2L);

        Herramienta herramienta = new Herramienta();
        herramienta.setNombre("Máquina de corte");
        herramienta.setMarca("Wahl");
        herramienta.setActivo(null); // El servicio debe activarla por defecto
        herramienta.setCategoriaHerramienta(categoria);

        // Simulamos que la categoría con ID 2 ya existe en la base de datos
        when(categoriaHerramientaRepository.findById(2L)).thenReturn(Optional.of(categoria));

        // Simulamos que al guardar, el repositorio asigna el ID 1
        when(herramientaRepository.save(any(Herramienta.class))).thenAnswer(invocation -> {
            Herramienta h = invocation.getArgument(0);
            h.setId(1L);
            return h;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Herramienta resultado = herramientaService.guardar(herramienta);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Máquina de corte", resultado.getNombre());
        assertTrue(resultado.getActivo(), "La herramienta debe quedar activa por defecto");
        assertEquals(2L, resultado.getCategoriaHerramienta().getId(), "Debe asociarse la categoría existente");
        verify(categoriaHerramientaRepository, times(1)).findById(2L);
        verify(herramientaRepository, times(1)).save(herramienta);
    }

    @Test
    @DisplayName("Debería listar todas las herramientas")
    void listarTodasTest()
    {
        // --- 1. PREPARACIÓN ---
        Herramienta herramienta1 = new Herramienta();
        herramienta1.setNombre("Tijeras");
        Herramienta herramienta2 = new Herramienta();
        herramienta2.setNombre("Navaja");

        when(herramientaRepository.findAll()).thenReturn(List.of(herramienta1, herramienta2));

        // --- 2. EJECUCIÓN ---
        List<Herramienta> resultado = herramientaService.listarTodas();

        // --- 3. VERIFICACIÓN ---
        assertEquals(2, resultado.size(), "Deben retornarse las 2 herramientas simuladas");
        verify(herramientaRepository, times(1)).findAll();
    }
}
