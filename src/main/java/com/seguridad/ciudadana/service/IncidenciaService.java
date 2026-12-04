package com.seguridad.ciudadana.service;

import com.seguridad.ciudadana.model.Incidencia;
import com.seguridad.ciudadana.repository.IncidenciaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class IncidenciaService {

    private final IncidenciaRepository repository;

    public IncidenciaService(IncidenciaRepository repository) {
        this.repository = repository;
    }

    public List<Incidencia> listarTodas() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Incidencia guardar(Incidencia incidencia) {
        return repository.save(incidencia);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
