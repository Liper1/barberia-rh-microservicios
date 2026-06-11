package com.barberia.service_resenas.service;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import com.barberia.service_resenas.model.Resena;
import com.barberia.service_resenas.repository.ResenaRepository;
import reactor.core.publisher.Mono;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class ResenaServiceTest
{
    @Mock
    private ResenaRepository resenaRepository; // Simulamos el repositorio

    @Mock
    private WebClient.Builder webClientBuilder; // Simulamos la comunicación con clientes, barberos y citas

    @InjectMocks
    private ResenaService resenaService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar una reseña como no aprobada y enriquecerla con datos externos")
    void guardarResenaTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Resena resena = new Resena();
        resena.setClienteId(100L);
        resena.setBarberoId(200L);
        resena.setCitaId(10L);
        resena.setPuntuacion(5);
        resena.setComentario("Excelente atención");
        resena.setAprobada(null); // El servicio debe dejarla como no aprobada por defecto

        // Datos simulados que "devolverían" los otros microservicios
        Map<String, Object> datosSimulados = Map.of("id", 100, "nombres", "Juan");

        // Mock de la cadena de WebClient (indispensable para que no se quede pegado)
        WebClient webClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.just(datosSimulados));

        // Simulamos que al guardar, el repositorio asigna el ID 1
        when(resenaRepository.save(any(Resena.class))).thenAnswer(invocation -> {
            Resena r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Resena resultado = resenaService.guardar(resena);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado, "La reseña no debe ser nula");
        assertEquals(1L, resultado.getId());
        assertEquals(5, resultado.getPuntuacion());
        assertFalse(resultado.getAprobada(), "La reseña debe quedar como NO aprobada por defecto");
        assertNotNull(resultado.getDatosCliente(), "Los datos del cliente deben estar presentes");
        assertNotNull(resultado.getDatosBarbero(), "Los datos del barbero deben estar presentes");
        verify(resenaRepository, times(1)).save(resena);
    }

    @Test
    @DisplayName("Debería aprobar una reseña existente")
    void aprobarResenaTest()
    {
        // --- 1. PREPARACIÓN ---
        Resena resena = new Resena();
        resena.setId(7L);
        resena.setAprobada(false);

        // Simulamos que la reseña con ID 7 existe en la base de datos
        when(resenaRepository.findById(7L)).thenReturn(Optional.of(resena));
        // Al guardar, devolvemos el mismo objeto actualizado
        when(resenaRepository.save(any(Resena.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // --- 2. EJECUCIÓN ---
        Optional<Resena> resultado = resenaService.aprobar(7L);

        // --- 3. VERIFICACIÓN ---
        assertTrue(resultado.isPresent(), "La reseña debe existir");
        assertTrue(resultado.get().getAprobada(), "La reseña debe quedar aprobada");
        verify(resenaRepository, times(1)).save(resena);
    }
}
