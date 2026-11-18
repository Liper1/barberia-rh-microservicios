package com.barberia.service_citas.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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

    @Transactional
    public synchronized Cita crear(Cita cita)
    {
        if (cita.getFechaHora() == null || !cita.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha y hora deben ser futuras");
        }
        Map<?, ?> cliente = comoMapa(obtenerDatosCliente(cita.getClienteId()));
        Map<?, ?> barbero = comoMapa(obtenerDatosBarbero(cita.getBarberoId()));
        Map<?, ?> servicio = comoMapa(obtenerDatosServicio(cita.getServicioId()));
        if (cliente == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente no existe");
        if (barbero == null || Boolean.FALSE.equals(barbero.get("activo"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El barbero no existe o no está activo");
        }
        if (servicio == null || Boolean.FALSE.equals(servicio.get("activo"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El servicio no existe o no está activo");
        }
        int duracion = duracionDe(servicio);
        LocalDateTime inicio = cita.getFechaHora();
        LocalDateTime fin = inicio.plusMinutes(duracion);
        validarHorario(cita.getBarberoId(), inicio, fin);
        Map<Long, Integer> duraciones = new HashMap<>();
        duraciones.put(cita.getServicioId(), duracion);
        for (Cita otra : citaRepository.findByBarberoId(cita.getBarberoId())) {
            if (esCancelada(otra) || otra.getFechaHora() == null) continue;
            LocalDateTime otraFin = otra.getFechaHora().plusMinutes(duracionServicio(otra.getServicioId(), duraciones));
            if (inicio.isBefore(otraFin) && otra.getFechaHora().isBefore(fin)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El barbero ya tiene una cita en ese horario");
            }
        }
        cita.setId(null);
        cita.setEstadoCita(estadoPorNombre("Pendiente"));
        Cita guardada = citaRepository.save(cita);
        guardada.setDatosCliente(cliente);
        guardada.setDatosBarbero(barbero);
        guardada.setDatosServicio(servicio);
        crearRecordatorio(guardada);
        return guardada;
    }

    public List<Map<String, String>> ocupadas(Long barberoId, LocalDate fecha)
    {
        Map<Long, Integer> duraciones = new HashMap<>();
        List<Map<String, String>> bloques = new ArrayList<>();
        citaRepository.findByBarberoId(barberoId).stream()
                .filter(c -> c.getFechaHora() != null && c.getFechaHora().toLocalDate().equals(fecha) && !esCancelada(c))
                .sorted((a, b) -> a.getFechaHora().compareTo(b.getFechaHora()))
                .forEach(c -> {
                    LocalTime inicio = c.getFechaHora().toLocalTime();
                    Map<String, String> bloque = new LinkedHashMap<>();
                    bloque.put("inicio", inicio.toString());
                    bloque.put("fin", inicio.plusMinutes(duracionServicio(c.getServicioId(), duraciones)).toString());
                    bloques.add(bloque);
                });
        return bloques;
    }

    public EstadoCita estadoPorNombre(String nombre)
    {
        return estadoCitaRepository.findAll().stream()
                .filter(e -> nombre.equalsIgnoreCase(e.getNombre()))
                .findFirst()
                .orElseGet(() -> estadoCitaRepository.save(new EstadoCita(null, nombre)));
    }

    private boolean esCancelada(Cita cita)
    {
        return cita.getEstadoCita() != null && "Cancelada".equalsIgnoreCase(cita.getEstadoCita().getNombre());
    }

    private int duracionServicio(Long servicioId, Map<Long, Integer> cache)
    {
        return cache.computeIfAbsent(servicioId, id -> duracionDe(comoMapa(obtenerDatosServicio(id))));
    }

    private int duracionDe(Map<?, ?> servicio)
    {
        if (servicio != null && servicio.get("duracion") instanceof Number n) return n.intValue();
        return 30;
    }

    private void validarHorario(Long barberoId, LocalDateTime inicio, LocalDateTime fin)
    {
        List<?> horarios;
        try {
            horarios = webClientBuilder.build().get()
                    .uri(barberosServiceUrl + "/barberos/" + barberoId + "/horarios")
                    .retrieve().bodyToMono(List.class).block();
        } catch (Exception e) {
            return;
        }
        if (horarios == null) return;
        String[] dias = {"LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"};
        String dia = dias[inicio.getDayOfWeek().getValue() - 1];
        boolean dentro = horarios.stream().map(this::comoMapa).anyMatch(h -> h != null
                && dia.equalsIgnoreCase(String.valueOf(h.get("diaSemana")).replace("É", "E").replace("Á", "A"))
                && !inicio.toLocalTime().isBefore(LocalTime.parse(String.valueOf(h.get("horaInicio"))))
                && !fin.toLocalTime().isAfter(LocalTime.parse(String.valueOf(h.get("horaFin"))))
                && fin.toLocalDate().equals(inicio.toLocalDate()));
        if (!dentro) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El barbero no atiende en ese horario");
        }
    }

    private Map<?, ?> comoMapa(Object objeto)
    {
        return objeto instanceof Map<?, ?> m ? m : null;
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
