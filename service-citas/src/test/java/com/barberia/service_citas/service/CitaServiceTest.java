package com.barberia.service_citas.service;

import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import com.barberia.service_citas.model.Cita;
import com.barberia.service_citas.repository.CitaRepository;
import com.barberia.service_citas.repository.EstadoCitaRepository;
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
class CitaServiceTest
{
    @Mock
    private CitaRepository citaRepository; // Simulamos el repositorio

    @Mock
    private EstadoCitaRepository estadoCitaRepository; // Simulamos el repositorio de estados

    @Mock
    private WebClient.Builder webClientBuilder; // Simulamos la comunicación con otros microservicios

    @InjectMocks
    private CitaService citaService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar la cita validando cliente, barbero y servicio en otros microservicios y crear el recordatorio")
    void guardarCitaTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Cita cita = new Cita();
        cita.setClienteId(100L);
        cita.setBarberoId(200L);
        cita.setServicioId(300L);
        cita.setFechaHora(LocalDateTime.now().plusDays(2));

        // Datos simulados que "devolverían" los microservicios de clientes/barberos/servicios
        Map<String, Object> datosSimulados = Map.of("id", 100, "nombres", "Juan");

        // Mock de la cadena GET de WebClient (indispensable para que no se quede pegado)
        WebClient webClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        // Aquí entregamos los datos simulados del microservicio externo
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.just(datosSimulados));

        // Mock de la cadena POST (la cita crea automáticamente un recordatorio)
        WebClient.RequestBodyUriSpec postUriSpec = Mockito.mock(WebClient.RequestBodyUriSpec.class);
        WebClient.RequestBodySpec bodySpec = Mockito.mock(WebClient.RequestBodySpec.class);
        when(webClient.post()).thenReturn(postUriSpec);
        when(postUriSpec.uri(anyString())).thenReturn(bodySpec);
        when(bodySpec.contentType(any(MediaType.class))).thenReturn(bodySpec);
        when(bodySpec.bodyValue(any())).thenReturn(headersSpec);

        // Simulamos que al guardar, el repositorio asigna el ID 1
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocation -> {
            Cita c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Cita resultado = citaService.guardar(cita);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado, "La cita no debe ser nula");
        assertEquals(1L, resultado.getId());
        // La cita debe quedar enriquecida con los datos de los otros microservicios
        assertNotNull(resultado.getDatosCliente(), "Los datos del cliente deben estar presentes");
        assertNotNull(resultado.getDatosBarbero(), "Los datos del barbero deben estar presentes");
        assertNotNull(resultado.getDatosServicio(), "Los datos del servicio deben estar presentes");
        verify(citaRepository, times(1)).save(cita);
        // Verificamos que se disparó el POST al microservicio de recordatorios
        verify(webClient, times(1)).post();
    }

    @Test
    @DisplayName("No debería guardar la cita si el cliente no existe en el microservicio de clientes")
    void noGuardarCitaSinClienteTest()
    {
        // --- 1. PREPARACIÓN ---
        Cita cita = new Cita();
        cita.setClienteId(999L); // Cliente inexistente
        cita.setBarberoId(200L);
        cita.setServicioId(300L);

        WebClient webClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        // Mono.empty() simula que el microservicio externo no encontró el dato
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.empty());

        // --- 2. EJECUCIÓN ---
        Cita resultado = citaService.guardar(cita);

        // --- 3. VERIFICACIÓN ---
        assertNull(resultado, "La cita no debe guardarse si el cliente no existe");
        // El repositorio NUNCA debe ser llamado en este caso
        verify(citaRepository, never()).save(any(Cita.class));
    }
}
