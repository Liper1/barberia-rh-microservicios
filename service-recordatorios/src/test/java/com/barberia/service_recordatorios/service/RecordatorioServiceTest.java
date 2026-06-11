package com.barberia.service_recordatorios.service;

import java.time.LocalDateTime;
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
import com.barberia.service_recordatorios.model.Recordatorio;
import com.barberia.service_recordatorios.model.TipoRecordatorio;
import com.barberia.service_recordatorios.repository.RecordatorioRepository;
import com.barberia.service_recordatorios.repository.TipoRecordatorioRepository;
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
class RecordatorioServiceTest
{
    @Mock
    private RecordatorioRepository recordatorioRepository; // Simulamos el repositorio

    @Mock
    private TipoRecordatorioRepository tipoRecordatorioRepository; // Simulamos el repositorio de tipos

    @Mock
    private WebClient.Builder webClientBuilder; // Simulamos la comunicación con citas y clientes

    @InjectMocks
    private RecordatorioService recordatorioService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar un recordatorio como no enviado y enriquecerlo con datos externos")
    void guardarRecordatorioTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        TipoRecordatorio tipo = new TipoRecordatorio();
        tipo.setId(1L);

        Recordatorio recordatorio = new Recordatorio();
        recordatorio.setCitaId(10L);
        recordatorio.setClienteId(100L);
        recordatorio.setMensaje("Recuerda tu cita");
        recordatorio.setFechaEnvio(LocalDateTime.now().plusDays(1));
        recordatorio.setEnviado(null); // El servicio debe marcarlo como no enviado por defecto
        recordatorio.setTipoRecordatorio(tipo);

        // Simulamos que el tipo con ID 1 ya existe en la base de datos
        when(tipoRecordatorioRepository.findById(1L)).thenReturn(Optional.of(tipo));

        // Datos simulados que "devolverían" los microservicios de citas y clientes
        Map<String, Object> datosSimulados = Map.of("id", 10);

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
        when(recordatorioRepository.save(any(Recordatorio.class))).thenAnswer(invocation -> {
            Recordatorio r = invocation.getArgument(0);
            r.setId(1L);
            return r;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Recordatorio resultado = recordatorioService.guardar(recordatorio);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado, "El recordatorio no debe ser nulo");
        assertEquals(1L, resultado.getId());
        assertFalse(resultado.getEnviado(), "El recordatorio debe quedar como NO enviado por defecto");
        assertNotNull(resultado.getDatosCita(), "Los datos de la cita deben estar presentes");
        assertNotNull(resultado.getDatosCliente(), "Los datos del cliente deben estar presentes");
        verify(tipoRecordatorioRepository, times(1)).findById(1L);
        verify(recordatorioRepository, times(1)).save(recordatorio);
    }

    @Test
    @DisplayName("Debería marcar un recordatorio como enviado")
    void marcarEnviadoTest()
    {
        // --- 1. PREPARACIÓN ---
        Recordatorio recordatorio = new Recordatorio();
        recordatorio.setId(5L);
        recordatorio.setEnviado(false);

        // Simulamos que el recordatorio con ID 5 existe en la base de datos
        when(recordatorioRepository.findById(5L)).thenReturn(Optional.of(recordatorio));
        // Al guardar, devolvemos el mismo objeto actualizado
        when(recordatorioRepository.save(any(Recordatorio.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // --- 2. EJECUCIÓN ---
        Optional<Recordatorio> resultado = recordatorioService.marcarEnviado(5L);

        // --- 3. VERIFICACIÓN ---
        assertTrue(resultado.isPresent(), "El recordatorio debe existir");
        assertTrue(resultado.get().getEnviado(), "El recordatorio debe quedar marcado como enviado");
        verify(recordatorioRepository, times(1)).save(recordatorio);
    }
}
