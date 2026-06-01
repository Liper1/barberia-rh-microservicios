package com.barberia.service_resenas.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.barberia.service_resenas.model.Resena;
import com.barberia.service_resenas.repository.ResenaRepository;
import jakarta.transaction.Transactional;

@Service
public class ResenaService
{
    @Autowired
    private ResenaRepository resenaRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${clientes.service.url}")
    private String clientesServiceUrl;

    @Value("${barberos.service.url}")
    private String barberosServiceUrl;

    @Value("${citas.service.url}")
    private String citasServiceUrl;

    public List<Resena> listarTodas()
    {
        List<Resena> resenas = resenaRepository.findAll();
        resenas.forEach(this::enriquecer);
        return resenas;
    }

    public Optional<Resena> buscarPorId(Long id)
    {
        return resenaRepository.findById(id).map(r -> {
            enriquecer(r);
            return r;
        });
    }

    public List<Resena> buscarPorBarbero(Long barberoId)
    {
        List<Resena> resenas = resenaRepository.findByBarberoId(barberoId);
        resenas.forEach(this::enriquecer);
        return resenas;
    }

    public List<Resena> buscarPorCliente(Long clienteId)
    {
        List<Resena> resenas = resenaRepository.findByClienteId(clienteId);
        resenas.forEach(this::enriquecer);
        return resenas;
    }

    public List<Resena> listarAprobadas()
    {
        List<Resena> resenas = resenaRepository.findByAprobadaTrue();
        resenas.forEach(this::enriquecer);
        return resenas;
    }

    @Transactional
    public Resena guardar(Resena resena)
    {
        if (resena.getAprobada() == null) {
            resena.setAprobada(false);
        }
        Resena guardada = resenaRepository.save(resena);
        enriquecer(guardada);
        return guardada;
    }

    @Transactional
    public Optional<Resena> aprobar(Long id)
    {
        return resenaRepository.findById(id).map(r -> {
            r.setAprobada(true);
            Resena actualizada = resenaRepository.save(r);
            enriquecer(actualizada);
            return actualizada;
        });
    }

    @Transactional
    public Optional<Resena> rechazar(Long id)
    {
        return resenaRepository.findById(id).map(r -> {
            r.setAprobada(false);
            Resena actualizada = resenaRepository.save(r);
            enriquecer(actualizada);
            return actualizada;
        });
    }

    @Transactional
    public void eliminar(Long id)
    {
        resenaRepository.deleteById(id);
    }

    private void enriquecer(Resena resena)
    {
        resena.setDatosCliente(obtenerDatosCliente(resena.getClienteId()));
        resena.setDatosBarbero(obtenerDatosBarbero(resena.getBarberoId()));
        resena.setDatosCita(obtenerDatosCita(resena.getCitaId()));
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
}
