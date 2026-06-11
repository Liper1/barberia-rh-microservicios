package com.barberia.service_pagos.service;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import com.barberia.service_pagos.model.Pago;
import com.barberia.service_pagos.repository.EstadoPagoRepository;
import com.barberia.service_pagos.repository.MetodoPagoRepository;
import com.barberia.service_pagos.repository.PagoRepository;
import reactor.core.publisher.Mono;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class PagoServiceTest
{
    @Mock
    private PagoRepository pagoRepository; // Simulamos el repositorio

    @Mock
    private MetodoPagoRepository metodoPagoRepository; // Simulamos el repositorio de métodos de pago

    @Mock
    private EstadoPagoRepository estadoPagoRepository; // Simulamos el repositorio de estados de pago

    @Mock
    private WebClient.Builder webClientBuilder; // Simulamos la comunicación con el microservicio de citas

    @InjectMocks
    private PagoService pagoService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar el pago validando que la cita exista en el microservicio de citas")
    void guardarPagoTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Pago pago = new Pago();
        pago.setCitaId(10L);
        pago.setMonto(new BigDecimal("15000"));

        // Datos simulados que "devolvería" el microservicio de citas
        Map<String, Object> citaSimulada = Map.of("id", 10, "observaciones", "Corte clásico");

        // Mock de la cadena de WebClient (indispensable para que no se quede pegado)
        WebClient webClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.just(citaSimulada));

        // Simulamos que al guardar, el repositorio asigna el ID 1
        when(pagoRepository.save(any(Pago.class))).thenAnswer(invocation -> {
            Pago p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Pago resultado = pagoService.guardar(pago);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado, "El pago no debe ser nulo");
        assertEquals(1L, resultado.getId());
        assertEquals(new BigDecimal("15000"), resultado.getMonto());
        // El servicio debe asignar la fecha de pago automáticamente si viene nula
        assertNotNull(resultado.getFechaPago(), "La fecha de pago debe asignarse automáticamente");
        // El pago debe quedar enriquecido con los datos de la cita
        assertNotNull(resultado.getDatosCita(), "Los datos de la cita deben estar presentes");
        verify(pagoRepository, times(1)).save(pago);
    }

    @Test
    @DisplayName("No debería guardar el pago si la cita no existe")
    void noGuardarPagoSinCitaTest()
    {
        // --- 1. PREPARACIÓN ---
        Pago pago = new Pago();
        pago.setCitaId(999L); // Cita inexistente
        pago.setMonto(new BigDecimal("15000"));

        WebClient webClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        // Mono.empty() simula que el microservicio de citas no encontró la cita
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.empty());

        // --- 2. EJECUCIÓN ---
        Pago resultado = pagoService.guardar(pago);

        // --- 3. VERIFICACIÓN ---
        assertNull(resultado, "El pago no debe guardarse si la cita no existe");
        // El repositorio NUNCA debe ser llamado en este caso
        verify(pagoRepository, never()).save(any(Pago.class));
    }
}
