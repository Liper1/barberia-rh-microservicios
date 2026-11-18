package com.barberia.service_clientes.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.barberia.service_clientes.model.Cliente;
import com.barberia.service_clientes.model.TipoCliente;
import com.barberia.service_clientes.repository.ClienteRepository;
import com.barberia.service_clientes.repository.TipoClienteRepository;
import jakarta.transaction.Transactional;

@Service
public class ClienteService
{
    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private TipoClienteRepository tipoClienteRepository;

    public List<Cliente> listarTodos()
    {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> buscarPorId(Long id)
    {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> buscarPorRut(String rut)
    {
        return clienteRepository.findByRut(rut);
    }

    public Optional<Cliente> buscarPorEmail(String email)
    {
        return clienteRepository.findFirstByEmailIgnoreCase(email);
    }

    @Transactional
    public Cliente guardar(Cliente cliente)
    {
        if (cliente.getTipoCliente() != null && cliente.getTipoCliente().getId() != null) {
            TipoCliente tipo = tipoClienteRepository.findById(cliente.getTipoCliente().getId())
                    .orElse(cliente.getTipoCliente());
            cliente.setTipoCliente(tipo);
        }

        if (cliente.getFechaRegistro() == null) {
            cliente.setFechaRegistro(LocalDate.now());
        }

        return clienteRepository.save(cliente);
    }

    @Transactional
    public void eliminar(Long id)
    {
        clienteRepository.deleteById(id);
    }

    public List<TipoCliente> listarTipos()
    {
        return tipoClienteRepository.findAll();
    }

    public Optional<TipoCliente> buscarTipoPorId(Long id)
    {
        return tipoClienteRepository.findById(id);
    }

    @Transactional
    public TipoCliente guardarTipo(TipoCliente tipo)
    {
        return tipoClienteRepository.save(tipo);
    }
}
