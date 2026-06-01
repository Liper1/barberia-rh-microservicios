package com.barberia.service_herramientas.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.barberia.service_herramientas.model.CategoriaHerramienta;
import com.barberia.service_herramientas.model.EstadoHerramienta;
import com.barberia.service_herramientas.model.Herramienta;
import com.barberia.service_herramientas.repository.CategoriaHerramientaRepository;
import com.barberia.service_herramientas.repository.EstadoHerramientaRepository;
import com.barberia.service_herramientas.repository.HerramientaRepository;
import jakarta.transaction.Transactional;

@Service
public class HerramientaService
{
    @Autowired
    private HerramientaRepository herramientaRepository;

    @Autowired
    private CategoriaHerramientaRepository categoriaHerramientaRepository;

    @Autowired
    private EstadoHerramientaRepository estadoHerramientaRepository;

    public List<Herramienta> listarTodas()
    {
        return herramientaRepository.findAll();
    }

    public List<Herramienta> listarActivas()
    {
        return herramientaRepository.findByActivoTrue();
    }

    public Optional<Herramienta> buscarPorId(Long id)
    {
        return herramientaRepository.findById(id);
    }

    @Transactional
    public Herramienta guardar(Herramienta herramienta)
    {
        if (herramienta.getCategoriaHerramienta() != null && herramienta.getCategoriaHerramienta().getId() != null) {
            CategoriaHerramienta cat = categoriaHerramientaRepository
                    .findById(herramienta.getCategoriaHerramienta().getId())
                    .orElse(herramienta.getCategoriaHerramienta());
            herramienta.setCategoriaHerramienta(cat);
        }
        if (herramienta.getEstadoHerramienta() != null && herramienta.getEstadoHerramienta().getId() != null) {
            EstadoHerramienta estado = estadoHerramientaRepository
                    .findById(herramienta.getEstadoHerramienta().getId())
                    .orElse(herramienta.getEstadoHerramienta());
            herramienta.setEstadoHerramienta(estado);
        }
        if (herramienta.getActivo() == null) {
            herramienta.setActivo(true);
        }
        return herramientaRepository.save(herramienta);
    }

    @Transactional
    public void eliminar(Long id)
    {
        herramientaRepository.deleteById(id);
    }

    public List<CategoriaHerramienta> listarCategorias()
    {
        return categoriaHerramientaRepository.findAll();
    }

    public Optional<CategoriaHerramienta> buscarCategoriaPorId(Long id)
    {
        return categoriaHerramientaRepository.findById(id);
    }

    @Transactional
    public CategoriaHerramienta guardarCategoria(CategoriaHerramienta categoria)
    {
        return categoriaHerramientaRepository.save(categoria);
    }

    public List<EstadoHerramienta> listarEstados()
    {
        return estadoHerramientaRepository.findAll();
    }

    public Optional<EstadoHerramienta> buscarEstadoPorId(Long id)
    {
        return estadoHerramientaRepository.findById(id);
    }

    @Transactional
    public EstadoHerramienta guardarEstado(EstadoHerramienta estado)
    {
        return estadoHerramientaRepository.save(estado);
    }
}
