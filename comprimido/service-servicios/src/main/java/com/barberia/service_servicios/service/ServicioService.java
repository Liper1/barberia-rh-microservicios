package com.barberia.service_servicios.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.barberia.service_servicios.model.CategoriaServicio;
import com.barberia.service_servicios.model.Servicio;
import com.barberia.service_servicios.repository.CategoriaServicioRepository;
import com.barberia.service_servicios.repository.ServicioRepository;
import jakarta.transaction.Transactional;

@Service
public class ServicioService
{
    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private CategoriaServicioRepository categoriaServicioRepository;

    public List<Servicio> listarTodos()
    {
        return servicioRepository.findAll();
    }

    public List<Servicio> listarActivos()
    {
        return servicioRepository.findByActivoTrue();
    }

    public Optional<Servicio> buscarPorId(Long id)
    {
        return servicioRepository.findById(id);
    }

    @Transactional
    public Servicio guardar(Servicio servicio)
    {
        if (servicio.getCategoria() != null && servicio.getCategoria().getId() != null) {
            CategoriaServicio cat = categoriaServicioRepository.findById(servicio.getCategoria().getId())
                    .orElse(servicio.getCategoria());
            servicio.setCategoria(cat);
        }

        if (servicio.getActivo() == null) {
            servicio.setActivo(true);
        }

        return servicioRepository.save(servicio);
    }

    @Transactional
    public void eliminar(Long id)
    {
        servicioRepository.deleteById(id);
    }

    public List<CategoriaServicio> listarCategorias()
    {
        return categoriaServicioRepository.findAll();
    }

    public Optional<CategoriaServicio> buscarCategoriaPorId(Long id)
    {
        return categoriaServicioRepository.findById(id);
    }

    @Transactional
    public CategoriaServicio guardarCategoria(CategoriaServicio categoria)
    {
        return categoriaServicioRepository.save(categoria);
    }
}
