package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.entity.Recompensa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecompensaRepository extends JpaRepository<Recompensa, Long> {

    List<Recompensa> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    @Query("select coalesce(sum(r.puntos), 0L) from Recompensa r where r.usuario.id = :usuarioId")
    Long saldoPorUsuario(@Param("usuarioId") Long usuarioId);
}
