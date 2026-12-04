package com.seguridad.ciudadana.repository;

import com.seguridad.ciudadana.model.Incidencia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findAllByOrderByIdDesc();
}
