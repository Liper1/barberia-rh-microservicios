package com.barberia.service_recordatorios.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.barberia.service_recordatorios.model.Recordatorio;
import com.barberia.service_recordatorios.model.TipoRecordatorio;
import com.barberia.service_recordatorios.repository.RecordatorioRepository;
import com.barberia.service_recordatorios.repository.TipoRecordatorioRepository;
import jakarta.transaction.Transactional;

@Service
public class RecordatorioService
{
    @Autowired
    private RecordatorioRepository recordatorioRepository;

    @Autowired
    private TipoRecordatorioRepository tipoRecordatorioRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${citas.service.url}")
    private String citasServiceUrl;

    @Value("${clientes.service.url}")
    private String clientesServiceUrl;

    public List<Recordatorio> listarTodos()
    {
        List<Recordatorio> recordatorios = recordatorioRepository.findAll();
        recordatorios.forEach(this::enriquecer);
        return recordatorios;
    }

    public Optional<Recordatorio> buscarPorId(Long id)
    {
        return recordatorioRepository.findById(id).map(r -> {
            enriquecer(r);
            return r;
        });
    }

    public List<Recordatorio> buscarPorCita(Long citaId)
    {
        List<Recordatorio> recordatorios = recordatorioRepository.findByCitaId(citaId);
        recordatorios.forEach(this::enriquecer);
        return recordatorios;
    }

    public List<Recordatorio> buscarPorCliente(Long clienteId)
    {
        List<Recordatorio> recordatorios = recordatorioRepository.findByClienteId(clienteId);
        recordatorios.forEach(this::enriquecer);
        return recordatorios;
    }

    public List<Recordatorio> listarPendientes()
    {
        List<Recordatorio> recordatorios = recordatorioRepository.findByEnviadoFalse();
        recordatorios.forEach(this::enriquecer);
        return recordatorios;
    }

    @Transactional
    public Recordatorio guardar(Recordatorio recordatorio)
    {
        if (recordatorio.getTipoRecordatorio() != null && recordatorio.getTipoRecordatorio().getId() != null) {
            TipoRecordatorio tipo = tipoRecordatorioRepository.findById(recordatorio.getTipoRecordatorio().getId())
                    .orElse(recordatorio.getTipoRecordatorio());
            recordatorio.setTipoRecordatorio(tipo);
        }
        if (recordatorio.getEnviado() == null) {
            recordatorio.setEnviado(false);
        }
        Recordatorio guardado = recordatorioRepository.save(recordatorio);
        enriquecer(guardado);
        return guardado;
    }

    @Transactional
    public Optional<Recordatorio> marcarEnviado(Long id)
    {
        return recordatorioRepository.findById(id).map(r -> {
            r.setEnviado(true);
            Recordatorio actualizado = recordatorioRepository.save(r);
            enriquecer(actualizado);
            return actualizado;
        });
    }

    @Transactional
    public void eliminar(Long id)
    {
        recordatorioRepository.deleteById(id);
    }

    public List<TipoRecordatorio> listarTipos()
    {
        return tipoRecordatorioRepository.findAll();
    }

    public Optional<TipoRecordatorio> buscarTipoPorId(Long id)
    {
        return tipoRecordatorioRepository.findById(id);
    }

    @Transactional
    public TipoRecordatorio guardarTipo(TipoRecordatorio tipo)
    {
        return tipoRecordatorioRepository.save(tipo);
    }

    private void enriquecer(Recordatorio recordatorio)
    {
        recordatorio.setDatosCita(obtenerDatosCita(recordatorio.getCitaId()));
        recordatorio.setDatosCliente(obtenerDatosCliente(recordatorio.getClienteId()));
    }

    public Object obtenerDatosCita(Long citaId)
    {
        try {
            return webClientBuilder.build()
                    .get()
                    .uri(citasServiceUrl + "/citas/" + citaId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception e) {
            return null;
        }
    }

    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void procesarRecordatoriosPendientes()
    {
        List<Recordatorio> pendientes = recordatorioRepository
                .findByEnviadoFalseAndFechaEnvioLessThanEqual(LocalDateTime.now());

        for (Recordatorio r : pendientes) {
            r.setEnviado(true);
            recordatorioRepository.save(r);
            System.out.println("[RECORDATORIO] Enviado ID=" + r.getId()
                    + " | Tipo=" + (r.getTipoRecordatorio() != null ? r.getTipoRecordatorio().getNombre() : "N/A")
                    + " | ClienteId=" + r.getClienteId()
                    + " | Mensaje=" + r.getMensaje());
        }

        if (!pendientes.isEmpty()) {
            System.out.println("[RECORDATORIO] " + pendientes.size() + " recordatorio(s) procesado(s).");
        }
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
}
