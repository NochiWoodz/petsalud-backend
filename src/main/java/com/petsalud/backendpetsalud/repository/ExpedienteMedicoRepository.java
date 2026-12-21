package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpedienteMedicoRepository extends JpaRepository<ExpedienteMedico, Long> {

    List<ExpedienteMedico> findByMascotaIdOrderByFechaDesc(Long mascotaId);

    /** Registros con control proximo cuyo recordatorio aun no se ha enviado. */
    List<ExpedienteMedico> findByProximoControlBetweenAndRecordatorioEnviadoFalse(LocalDate desde, LocalDate hasta);

    boolean existsByMascotaId(Long mascotaId);
}
