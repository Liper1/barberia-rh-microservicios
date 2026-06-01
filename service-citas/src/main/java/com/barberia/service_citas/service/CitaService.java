package com.barberia.service_citas.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.barberia.service_citas.model.Cita;
import com.barberia.service_citas.model.EstadoCita;
import com.barberia.service_citas.repository.CitaRepository;
import com.barberia.service_citas.repository.EstadoCitaRepository;
import jakarta.transaction.Transactional;

@Service
public class CitaService
{
    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private EstadoCitaRepository estadoCitaRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${clientes.service.url}")
    private String clientesServiceUrl;

    @Value("${barberos.service.url}")
    private String barberosServiceUrl;

    @Value("${servicios.service.url}")
    private String serviciosServiceUrl;

    @Value("${recordatorios.service.url}")
    private String recordatoriosServiceUrl;

    public List<Cita> listarTodas()
    {
        List<Cita> citas = citaRepository.findAll();
        citas.forEach(this::enriquecer);
        return citas;
    }

    public Optional<Cita> buscarPorId(Long id)
    {
        return citaRepository.findById(id).map(cita -> {
            enriquecer(cita);
            return cita;
        });
    }

    public List<Cita> buscarPorCliente(Long clienteId)
    {
        List<Cita> citas = citaRepository.findByClienteId(clienteId);
        citas.forEach(this::enriquecer);
        return citas;
    }

    public List<Cita> buscarPorBarbero(Long barberoId)
    {
        List<Cita> citas = citaRepository.findByBarberoId(barberoId);
        citas.forEach(this::enriquecer);
        return citas;
    }

    public List<Cita> buscarPorEstado(Long estadoId)
    {
        List<Cita> citas = citaRepository.findByEstadoCitaId(estadoId);
        citas.forEach(this::enriquecer);
        return citas;
    }

    @Transactional
    public Cita guardar(Cita cita)
    {
        Object cliente = obtenerDatosCliente(cita.getClienteId());
        Object barbero = obtenerDatosBarbero(cita.getBarberoId());
        Object servicio = obtenerDatosServicio(cita.getServicioId());

        if (cliente == null || barbero == null || servicio == null) {
            return null;
        }

        if (cita.getEstadoCita() != null && cita.getEstadoCita().getId() != null) {
            EstadoCita estado = estadoCitaRepository.findById(cita.getEstadoCita().getId())
                    .orElse(cita.getEstadoCita());
            cita.setEstadoCita(estado);
        }

        Cita guardada = citaRepository.save(cita);
        guardada.setDatosCliente(cliente);
        guardada.setDatosBarbero(barbero);
        guardada.setDatosServicio(servicio);
        crearRecordatorio(guardada);
        return guardada;
    }

    @Transactional
    public Optional<Cita> cambiarEstado(Long citaId, Long estadoId)
    {
        return citaRepository.findById(citaId).map(cita -> {
            EstadoCita estado = estadoCitaRepository.findById(estadoId).orElse(null);
            cita.setEstadoCita(estado);
            Cita actualizada = citaRepository.save(cita);
            enriquecer(actualizada);
            return actualizada;
        });
    }

    @Transactional
    public void eliminar(Long id)
    {
        citaRepository.deleteById(id);
    }

    public List<EstadoCita> listarEstados()
    {
        return estadoCitaRepository.findAll();
    }

    public Optional<EstadoCita> buscarEstadoPorId(Long id)
    {
        return estadoCitaRepository.findById(id);
    }

    @Transactional
    public EstadoCita guardarEstado(EstadoCita estado)
    {
        return estadoCitaRepository.save(estado);
    }

    private void enriquecer(Cita cita)
    {
        cita.setDatosCliente(obtenerDatosCliente(cita.getClienteId()));
        cita.setDatosBarbero(obtenerDatosBarbero(cita.getBarberoId()));
        cita.setDatosServicio(obtenerDatosServicio(cita.getServicioId()));
    }

    public Object obtenerDatosCliente(Long clienteId)
    {
        try {
            return webClientBuilder.build()
                    .get()
                    .uri(clientesServiceUrl + "/clientes/" + clienteId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception e) {
            return null;
        }
    }

    public Object obtenerDatosBarbero(Long barberoId)
    {
        try {
            return webClientBuilder.build()
                    .get()
                    .uri(barberosServiceUrl + "/barberos/" + barberoId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception e) {
            return null;
        }
    }

    public Object obtenerDatosServicio(Long servicioId)
    {
        try {
            return webClientBuilder.build()
                    .get()
                    .uri(serviciosServiceUrl + "/servicios/" + servicioId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception e) {
            return null;
        }
    }

    private void crearRecordatorio(Cita cita)
    {
        if (cita.getFechaHora() == null || cita.getClienteId() == null) return;

        try {
            java.util.Map<String, Object> recordatorio = new java.util.HashMap<>();
            recordatorio.put("citaId", cita.getId());
            recordatorio.put("clienteId", cita.getClienteId());
            recordatorio.put("mensaje", "Recuerda tu cita programada para " + cita.getFechaHora());
            recordatorio.put("fechaEnvio", cita.getFechaHora().minusHours(24).toString());
            recordatorio.put("enviado", false);
            recordatorio.put("tipoRecordatorio", java.util.Map.of("id", 1));

            webClientBuilder.build()
                    .post()
                    .uri(recordatoriosServiceUrl + "/recordatorios")
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .bodyValue(recordatorio)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception e) {
            System.out.println("[CITAS] No se pudo crear recordatorio para cita ID=" + cita.getId() + ": " + e.getMessage());
        }
    }
}
