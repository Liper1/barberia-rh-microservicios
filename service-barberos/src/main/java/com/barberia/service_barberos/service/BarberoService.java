package com.barberia.service_barberos.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.barberia.service_barberos.model.Barbero;
import com.barberia.service_barberos.model.Especialidad;
import com.barberia.service_barberos.model.HorarioBarbero;
import com.barberia.service_barberos.repository.BarberoRepository;
import com.barberia.service_barberos.repository.EspecialidadRepository;
import com.barberia.service_barberos.repository.HorarioBarberoRepository;
import jakarta.transaction.Transactional;

@Service
public class BarberoService
{
    @Autowired
    private BarberoRepository barberoRepository;

    @Autowired
    private EspecialidadRepository especialidadRepository;

    @Autowired
    private HorarioBarberoRepository horarioBarberoRepository;

    public List<Barbero> listarTodos()
    {
        return barberoRepository.findAll();
    }

    public List<Barbero> listarActivos()
    {
        return barberoRepository.findByActivoTrue();
    }

    public Optional<Barbero> buscarPorId(Long id)
    {
        return barberoRepository.findById(id);
    }

    @Transactional
    public Barbero guardar(Barbero barbero)
    {
        if (barbero.getEspecialidad() != null && barbero.getEspecialidad().getId() != null) {
            Especialidad esp = especialidadRepository.findById(barbero.getEspecialidad().getId())
                    .orElse(barbero.getEspecialidad());
            barbero.setEspecialidad(esp);
        }

        if (barbero.getActivo() == null) {
            barbero.setActivo(true);
        }

        return barberoRepository.save(barbero);
    }

    @Transactional
    public void eliminar(Long id)
    {
        barberoRepository.deleteById(id);
    }

    public List<Especialidad> listarEspecialidades()
    {
        return especialidadRepository.findAll();
    }

    public Optional<Especialidad> buscarEspecialidadPorId(Long id)
    {
        return especialidadRepository.findById(id);
    }

    @Transactional
    public Especialidad guardarEspecialidad(Especialidad especialidad)
    {
        return especialidadRepository.save(especialidad);
    }

    public List<HorarioBarbero> listarHorariosPorBarbero(Long barberoId)
    {
        return horarioBarberoRepository.findByBarberoId(barberoId);
    }

    @Transactional
    public HorarioBarbero guardarHorario(Long barberoId, HorarioBarbero horario)
    {
        Barbero barbero = barberoRepository.findById(barberoId).orElse(null);
        horario.setBarbero(barbero);
        return horarioBarberoRepository.save(horario);
    }

    @Transactional
    public void eliminarHorario(Long id)
    {
        horarioBarberoRepository.deleteById(id);
    }
}
