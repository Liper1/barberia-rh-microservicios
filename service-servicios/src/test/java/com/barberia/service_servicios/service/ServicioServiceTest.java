package com.barberia.service_servicios.service;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.barberia.service_servicios.model.Servicio;
import com.barberia.service_servicios.repository.CategoriaServicioRepository;
import com.barberia.service_servicios.repository.ServicioRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class ServicioServiceTest
{
    @Mock
    private ServicioRepository servicioRepository; // Simulamos el repositorio

    @Mock
    private CategoriaServicioRepository categoriaServicioRepository; // Simulamos el repositorio de categorías

    @InjectMocks
    private ServicioService servicioService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar un servicio correctamente y activarlo por defecto")
    void guardarServicioTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Servicio servicio = new Servicio();
        servicio.setNombre("Corte clásico");
        servicio.setPrecio(new BigDecimal("12000"));
        servicio.setDuracion(30);
        servicio.setActivo(null); // El servicio debe activarse por defecto

        // Simulamos que al guardar, el repositorio asigna el ID 1
        when(servicioRepository.save(any(Servicio.class))).thenAnswer(invocation -> {
            Servicio s = invocation.getArgument(0);
            s.setId(1L);
            return s;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Servicio resultado = servicioService.guardar(servicio);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Corte clásico", resultado.getNombre());
        assertEquals(new BigDecimal("12000"), resultado.getPrecio());
        assertTrue(resultado.getActivo(), "El servicio debe quedar activo por defecto");
        verify(servicioRepository, times(1)).save(servicio);
    }

    @Test
    @DisplayName("Debería buscar un servicio por su ID")
    void buscarPorIdTest()
    {
        // --- 1. PREPARACIÓN ---
        Servicio servicio = new Servicio();
        servicio.setId(3L);
        servicio.setNombre("Afeitado premium");

        // Simulamos que el servicio con ID 3 existe en la base de datos
        when(servicioRepository.findById(3L)).thenReturn(Optional.of(servicio));

        // --- 2. EJECUCIÓN ---
        Optional<Servicio> resultado = servicioService.buscarPorId(3L);

        // --- 3. VERIFICACIÓN ---
        assertTrue(resultado.isPresent(), "El servicio debe existir");
        assertEquals("Afeitado premium", resultado.get().getNombre());
        verify(servicioRepository, times(1)).findById(3L);
    }
}
