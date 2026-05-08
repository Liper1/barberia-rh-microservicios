package com.barberia.service_pagos.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.barberia.service_pagos.model.EstadoPago;
import com.barberia.service_pagos.model.MetodoPago;
import com.barberia.service_pagos.model.Pago;
import com.barberia.service_pagos.repository.EstadoPagoRepository;
import com.barberia.service_pagos.repository.MetodoPagoRepository;
import com.barberia.service_pagos.repository.PagoRepository;
import jakarta.transaction.Transactional;

@Service
public class PagoService
{
    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private MetodoPagoRepository metodoPagoRepository;

    @Autowired
    private EstadoPagoRepository estadoPagoRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${citas.service.url}")
    private String citasServiceUrl;

    public List<Pago> listarTodos()
    {
        List<Pago> pagos = pagoRepository.findAll();
        pagos.forEach(p -> p.setDatosCita(obtenerDatosCita(p.getCitaId())));
        return pagos;
    }

    public Optional<Pago> buscarPorId(Long id)
    {
        return pagoRepository.findById(id).map(p -> {
            p.setDatosCita(obtenerDatosCita(p.getCitaId()));
            return p;
        });
    }

    public List<Pago> buscarPorCita(Long citaId)
    {
        List<Pago> pagos = pagoRepository.findByCitaId(citaId);
        pagos.forEach(p -> p.setDatosCita(obtenerDatosCita(p.getCitaId())));
        return pagos;
    }

    public List<Pago> buscarPorEstado(Long estadoId)
    {
        List<Pago> pagos = pagoRepository.findByEstadoPagoId(estadoId);
        pagos.forEach(p -> p.setDatosCita(obtenerDatosCita(p.getCitaId())));
        return pagos;
    }

    @Transactional
    public Pago guardar(Pago pago)
    {
        Object cita = obtenerDatosCita(pago.getCitaId());

        if (cita == null) {
            return null;
        }

        if (pago.getMetodoPago() != null && pago.getMetodoPago().getId() != null) {
            MetodoPago metodo = metodoPagoRepository.findById(pago.getMetodoPago().getId())
                    .orElse(pago.getMetodoPago());
            pago.setMetodoPago(metodo);
        }

        if (pago.getEstadoPago() != null && pago.getEstadoPago().getId() != null) {
            EstadoPago estado = estadoPagoRepository.findById(pago.getEstadoPago().getId())
                    .orElse(pago.getEstadoPago());
            pago.setEstadoPago(estado);
        }

        if (pago.getFechaPago() == null) {
            pago.setFechaPago(LocalDateTime.now());
        }

        Pago guardado = pagoRepository.save(pago);
        guardado.setDatosCita(cita);
        return guardado;
    }

    @Transactional
    public Optional<Pago> cambiarEstado(Long pagoId, Long estadoId)
    {
        return pagoRepository.findById(pagoId).map(pago -> {
            EstadoPago estado = estadoPagoRepository.findById(estadoId).orElse(null);
            pago.setEstadoPago(estado);
            Pago actualizado = pagoRepository.save(pago);
            actualizado.setDatosCita(obtenerDatosCita(actualizado.getCitaId()));
            return actualizado;
        });
    }

    @Transactional
    public void eliminar(Long id)
    {
        pagoRepository.deleteById(id);
    }

    public List<MetodoPago> listarMetodos()
    {
        return metodoPagoRepository.findAll();
    }

    public Optional<MetodoPago> buscarMetodoPorId(Long id)
    {
        return metodoPagoRepository.findById(id);
    }

    @Transactional
    public MetodoPago guardarMetodo(MetodoPago metodo)
    {
        return metodoPagoRepository.save(metodo);
    }

    public List<EstadoPago> listarEstados()
    {
        return estadoPagoRepository.findAll();
    }

    public Optional<EstadoPago> buscarEstadoPorId(Long id)
    {
        return estadoPagoRepository.findById(id);
    }

    @Transactional
    public EstadoPago guardarEstado(EstadoPago estado)
    {
        return estadoPagoRepository.save(estado);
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
