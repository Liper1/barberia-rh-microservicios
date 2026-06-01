package com.barberia.service_mobiliario.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.barberia.service_mobiliario.model.CategoriaMobiliario;
import com.barberia.service_mobiliario.model.EstadoMobiliario;
import com.barberia.service_mobiliario.model.Mobiliario;
import com.barberia.service_mobiliario.repository.CategoriaMobiliarioRepository;
import com.barberia.service_mobiliario.repository.EstadoMobiliarioRepository;
import com.barberia.service_mobiliario.repository.MobiliarioRepository;
import jakarta.transaction.Transactional;

@Service
public class MobiliarioService
{
    @Autowired
    private MobiliarioRepository mobiliarioRepository;

    @Autowired
    private CategoriaMobiliarioRepository categoriaMobiliarioRepository;

    @Autowired
    private EstadoMobiliarioRepository estadoMobiliarioRepository;

    public List<Mobiliario> listarTodos()
    {
        return mobiliarioRepository.findAll();
    }

    public List<Mobiliario> listarActivos()
    {
        return mobiliarioRepository.findByActivoTrue();
    }

    public Optional<Mobiliario> buscarPorId(Long id)
    {
        return mobiliarioRepository.findById(id);
    }

    @Transactional
    public Mobiliario guardar(Mobiliario mobiliario)
    {
        if (mobiliario.getCategoriaMobiliario() != null && mobiliario.getCategoriaMobiliario().getId() != null) {
            CategoriaMobiliario cat = categoriaMobiliarioRepository
                    .findById(mobiliario.getCategoriaMobiliario().getId())
                    .orElse(mobiliario.getCategoriaMobiliario());
            mobiliario.setCategoriaMobiliario(cat);
        }
        if (mobiliario.getEstadoMobiliario() != null && mobiliario.getEstadoMobiliario().getId() != null) {
            EstadoMobiliario estado = estadoMobiliarioRepository
                    .findById(mobiliario.getEstadoMobiliario().getId())
                    .orElse(mobiliario.getEstadoMobiliario());
            mobiliario.setEstadoMobiliario(estado);
        }
        if (mobiliario.getActivo() == null) {
            mobiliario.setActivo(true);
        }
        return mobiliarioRepository.save(mobiliario);
    }

    @Transactional
    public void eliminar(Long id)
    {
        mobiliarioRepository.deleteById(id);
    }

    public List<CategoriaMobiliario> listarCategorias()
    {
        return categoriaMobiliarioRepository.findAll();
    }

    public Optional<CategoriaMobiliario> buscarCategoriaPorId(Long id)
    {
        return categoriaMobiliarioRepository.findById(id);
    }

    @Transactional
    public CategoriaMobiliario guardarCategoria(CategoriaMobiliario categoria)
    {
        return categoriaMobiliarioRepository.save(categoria);
    }

    public List<EstadoMobiliario> listarEstados()
    {
        return estadoMobiliarioRepository.findAll();
    }

    public Optional<EstadoMobiliario> buscarEstadoPorId(Long id)
    {
        return estadoMobiliarioRepository.findById(id);
    }

    @Transactional
    public EstadoMobiliario guardarEstado(EstadoMobiliario estado)
    {
        return estadoMobiliarioRepository.save(estado);
    }
}
