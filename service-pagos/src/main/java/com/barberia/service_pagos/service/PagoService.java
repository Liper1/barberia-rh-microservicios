package com.barberia.service_pagos.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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

    @Transactional
    public synchronized Pago pagar(Pago pago, Long clienteId)
    {
        if (pago.getCitaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "citaId es obligatorio");
        }
        Map<?, ?> cita = obtenerDatosCita(pago.getCitaId()) instanceof Map<?, ?> m ? m : null;
        if (cita == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La cita no existe");
        }
        if (clienteId != null && !clienteId.equals(numero(cita.get("clienteId")))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta cita no es tuya");
        }
        String estadoCita = cita.get("estadoCita") instanceof Map<?, ?> e ? String.valueOf(e.get("nombre")) : "";
        if ("Cancelada".equalsIgnoreCase(estadoCita)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cita está cancelada");
        }
        boolean yaPagada = "Confirmada".equalsIgnoreCase(estadoCita) || "Completada".equalsIgnoreCase(estadoCita)
                || pagoRepository.findByCitaId(pago.getCitaId()).stream()
                        .anyMatch(p -> p.getEstadoPago() != null && "Pagado".equalsIgnoreCase(p.getEstadoPago().getNombre()));
        if (yaPagada) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cita ya está pagada");
        }
        Long metodoId = pago.getMetodoPagoId() != null ? pago.getMetodoPagoId()
                : pago.getMetodoPago() == null ? null : pago.getMetodoPago().getId();
        MetodoPago metodo = metodoId == null ? null : metodoPagoRepository.findById(metodoId).orElse(null);
        if (metodo == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Método de pago inválido");
        }
        String tarjeta = pago.getTarjeta() == null ? "" : pago.getTarjeta().replaceAll("[\\s-]", "");
        if (!tarjeta.matches("\\d{16}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La tarjeta debe tener 16 dígitos");
        }
        Object precio = cita.get("datosServicio") instanceof Map<?, ?> s ? s.get("precio") : null;
        if (!(precio instanceof Number)) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo obtener el precio del servicio");
        }
        boolean rechazado = tarjeta.equals("4000000000000002");
        Pago nuevo = new Pago();
        nuevo.setCitaId(pago.getCitaId());
        nuevo.setMonto(new BigDecimal(precio.toString()));
        nuevo.setFechaPago(LocalDateTime.now());
        nuevo.setMetodoPago(metodo);
        nuevo.setEstadoPago(estadoPorNombre(rechazado ? "Rechazado" : "Pagado"));
        nuevo.setObservaciones((rechazado ? "Pago rechazado por el emisor. " : "") + "Tarjeta terminada en " + tarjeta.substring(12));
        Pago guardado = pagoRepository.save(nuevo);
        if (!rechazado) {
            confirmarCita(pago.getCitaId());
        }
        guardado.setDatosCita(obtenerDatosCita(guardado.getCitaId()));
        return guardado;
    }

    public boolean esDelCliente(Pago pago, Long clienteId)
    {
        if (clienteId == null) return true;
        Object cita = pago.getDatosCita() != null ? pago.getDatosCita() : obtenerDatosCita(pago.getCitaId());
        return cita instanceof Map<?, ?> m && clienteId.equals(numero(m.get("clienteId")));
    }

    public EstadoPago estadoPorNombre(String nombre)
    {
        return estadoPagoRepository.findAll().stream()
                .filter(e -> nombre.equalsIgnoreCase(e.getNombre()))
                .findFirst()
                .orElseGet(() -> estadoPagoRepository.save(new EstadoPago(null, nombre)));
    }

    private void confirmarCita(Long citaId)
    {
        List<?> estados = webClientBuilder.build().get()
                .uri(citasServiceUrl + "/citas/estados")
                .retrieve().bodyToMono(List.class).block();
        Long confirmadaId = estados == null ? null : estados.stream()
                .filter(e -> e instanceof Map<?, ?> m && "Confirmada".equalsIgnoreCase(String.valueOf(m.get("nombre"))))
                .map(e -> numero(((Map<?, ?>) e).get("id")))
                .findFirst().orElse(null);
        if (confirmadaId == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No existe el estado Confirmada en citas");
        }
        webClientBuilder.build().put()
                .uri(citasServiceUrl + "/citas/" + citaId + "/estado/" + confirmadaId)
                .retrieve().bodyToMono(Object.class).block();
    }

    private Long numero(Object valor)
    {
        return valor instanceof Number n ? n.longValue() : null;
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
