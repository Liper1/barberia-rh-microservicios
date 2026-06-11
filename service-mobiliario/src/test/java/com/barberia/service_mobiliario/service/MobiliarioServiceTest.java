package com.barberia.service_mobiliario.service;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.barberia.service_mobiliario.model.Mobiliario;
import com.barberia.service_mobiliario.repository.CategoriaMobiliarioRepository;
import com.barberia.service_mobiliario.repository.EstadoMobiliarioRepository;
import com.barberia.service_mobiliario.repository.MobiliarioRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class MobiliarioServiceTest
{
    @Mock
    private MobiliarioRepository mobiliarioRepository; // Simulamos el repositorio

    @Mock
    private CategoriaMobiliarioRepository categoriaMobiliarioRepository; // Simulamos el repositorio de categorías

    @Mock
    private EstadoMobiliarioRepository estadoMobiliarioRepository; // Simulamos el repositorio de estados

    @InjectMocks
    private MobiliarioService mobiliarioService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar un mobiliario correctamente y activarlo por defecto")
    void guardarMobiliarioTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Mobiliario mobiliario = new Mobiliario();
        mobiliario.setNombre("Sillón de barbero");
        mobiliario.setMarca("Takara Belmont");
        mobiliario.setActivo(null); // El servicio debe activarlo por defecto

        // Simulamos que al guardar, el repositorio asigna el ID 1
        when(mobiliarioRepository.save(any(Mobiliario.class))).thenAnswer(invocation -> {
            Mobiliario m = invocation.getArgument(0);
            m.setId(1L);
            return m;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Mobiliario resultado = mobiliarioService.guardar(mobiliario);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Sillón de barbero", resultado.getNombre());
        assertTrue(resultado.getActivo(), "El mobiliario debe quedar activo por defecto");
        verify(mobiliarioRepository, times(1)).save(mobiliario);
    }

    @Test
    @DisplayName("Debería buscar un mobiliario por su ID")
    void buscarPorIdTest()
    {
        // --- 1. PREPARACIÓN ---
        Mobiliario mobiliario = new Mobiliario();
        mobiliario.setId(4L);
        mobiliario.setNombre("Espejo de pared");

        // Simulamos que el mobiliario con ID 4 existe en la base de datos
        when(mobiliarioRepository.findById(4L)).thenReturn(Optional.of(mobiliario));

        // --- 2. EJECUCIÓN ---
        Optional<Mobiliario> resultado = mobiliarioService.buscarPorId(4L);

        // --- 3. VERIFICACIÓN ---
        assertTrue(resultado.isPresent(), "El mobiliario debe existir");
        assertEquals("Espejo de pared", resultado.get().getNombre());
        verify(mobiliarioRepository, times(1)).findById(4L);
    }
}
