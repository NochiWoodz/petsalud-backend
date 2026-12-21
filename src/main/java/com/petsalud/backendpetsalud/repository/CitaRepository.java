package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByMascotaIdOrderByFechaHoraDesc(Long mascotaId);

    List<Cita> findByVeterinarioIdOrderByFechaHoraAsc(Long veterinarioId);

    List<Cita> findByFechaHoraBetweenOrderByFechaHoraAsc(LocalDateTime inicio, LocalDateTime fin);

    /** Citas vigentes (no canceladas) de un veterinario en un rango: base del calculo de disponibilidad. */
    List<Cita> findByVeterinarioIdAndFechaHoraBetweenAndEstadoNot(Long veterinarioId,
                                                                  LocalDateTime inicio,
                                                                  LocalDateTime fin,
                                                                  EstadoCita estado);

    /** Evita el doble agendamiento del mismo veterinario en el mismo bloque horario. */
    boolean existsByVeterinarioIdAndFechaHoraAndEstadoNot(Long veterinarioId, LocalDateTime fechaHora, EstadoCita estado);

    boolean existsByMascotaId(Long mascotaId);
}
