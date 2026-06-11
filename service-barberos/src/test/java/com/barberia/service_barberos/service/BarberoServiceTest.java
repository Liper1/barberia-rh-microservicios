package com.barberia.service_barberos.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.barberia.service_barberos.model.Barbero;
import com.barberia.service_barberos.model.Especialidad;
import com.barberia.service_barberos.repository.BarberoRepository;
import com.barberia.service_barberos.repository.EspecialidadRepository;
import com.barberia.service_barberos.repository.HorarioBarberoRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class BarberoServiceTest
{
    @Mock
    private BarberoRepository barberoRepository; // Simulamos el repositorio

    @Mock
    private EspecialidadRepository especialidadRepository; // Simulamos el repositorio de especialidades

    @Mock
    private HorarioBarberoRepository horarioBarberoRepository; // Simulamos el repositorio de horarios

    @InjectMocks
    private BarberoService barberoService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar un barbero con su especialidad y activarlo por defecto")
    void guardarBarberoTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Especialidad especialidad = new Especialidad();
        especialidad.setId(2L);

        Barbero barbero = new Barbero();
        barbero.setNombres("Pedro");
        barbero.setRut("12333444-5");
        barbero.setActivo(null); // El servicio debe activarlo por defecto
        barbero.setEspecialidad(especialidad);

        // Simulamos que la especialidad con ID 2 ya existe en la base de datos
        when(especialidadRepository.findById(2L)).thenReturn(Optional.of(especialidad));

        // Simulamos que al guardar, el repositorio asigna el ID 1
        when(barberoRepository.save(any(Barbero.class))).thenAnswer(invocation -> {
            Barbero b = invocation.getArgument(0);
            b.setId(1L);
            return b;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Barbero resultado = barberoService.guardar(barbero);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Pedro", resultado.getNombres());
        assertTrue(resultado.getActivo(), "El barbero debe quedar activo por defecto");
        assertEquals(2L, resultado.getEspecialidad().getId(), "Debe asociarse la especialidad existente");
        verify(especialidadRepository, times(1)).findById(2L);
        verify(barberoRepository, times(1)).save(barbero);
    }

    @Test
    @DisplayName("Debería listar todos los barberos")
    void listarTodosTest()
    {
        // --- 1. PREPARACIÓN ---
        Barbero barbero1 = new Barbero();
        barbero1.setNombres("Pedro");
        Barbero barbero2 = new Barbero();
        barbero2.setNombres("Diego");

        when(barberoRepository.findAll()).thenReturn(List.of(barbero1, barbero2));

        // --- 2. EJECUCIÓN ---
        List<Barbero> resultado = barberoService.listarTodos();

        // --- 3. VERIFICACIÓN ---
        assertEquals(2, resultado.size(), "Deben retornarse los 2 barberos simulados");
        verify(barberoRepository, times(1)).findAll();
    }
}
