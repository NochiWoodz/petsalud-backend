package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ExpedienteRequest;
import com.petsalud.backendpetsalud.dto.ExpedienteResponse;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Historial medico digital. Toda lectura queda registrada en el log de auditoria
 * (quien accedio a que expediente), en linea con el principio de responsabilidad
 * proactiva de la normativa de proteccion de datos personales.
 */
@Service
@Transactional(readOnly = true)
public class ExpedienteMedicoServiceImpl implements ExpedienteMedicoService {

    private static final Logger auditoria = LoggerFactory.getLogger("AUDITORIA");

    private final ExpedienteMedicoRepository expedienteRepository;
    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ControlAcceso controlAcceso;
    private final Clock clock;

    public ExpedienteMedicoServiceImpl(ExpedienteMedicoRepository expedienteRepository,
                                       MascotaRepository mascotaRepository, UsuarioRepository usuarioRepository,
                                       ControlAcceso controlAcceso, Clock clock) {
        this.expedienteRepository = expedienteRepository;
        this.mascotaRepository = mascotaRepository;
        this.usuarioRepository = usuarioRepository;
        this.controlAcceso = controlAcceso;
        this.clock = clock;
    }

    /** El veterinario responsable se toma del token, no del cuerpo de la peticion. */
    @Override
    @Transactional
    public ExpedienteResponse agregarRegistro(ExpedienteRequest request) {
        Mascota mascota = buscarMascota(request.mascotaId());
        Long vetId = controlAcceso.idUsuarioActual();
        Usuario veterinario = usuarioRepository.findById(vetId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Veterinario", vetId));

        ExpedienteMedico registro = expedienteRepository.save(ExpedienteMedico.builder()
                .mascota(mascota)
                .veterinario(veterinario)
                .fecha(LocalDateTime.now(clock))
                .tipo(request.tipo())
                .descripcion(request.descripcion().trim())
                .diagnostico(request.diagnostico())
                .tratamiento(request.tratamiento())
                .resultadoLaboratorio(request.resultadoLaboratorio())
                .proximoControl(request.proximoControl())
                .recordatorioEnviado(false)
                .build());
        auditoria.info("CREAR_EXPEDIENTE usuario={} mascota={} registro={}", vetId, mascota.getId(), registro.getId());
        return ExpedienteResponse.from(registro);
    }

    @Override
    public ExpedienteResponse obtener(Long id) {
        ExpedienteMedico registro = expedienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Registro medico", id));
        controlAcceso.verificarPropietarioOPersonal(registro.getMascota().getPropietario().getId());
        auditoria.info("LEER_EXPEDIENTE usuario={} registro={}", controlAcceso.idUsuarioActual(), id);
        return ExpedienteResponse.from(registro);
    }

    @Override
    public List<ExpedienteResponse> listarPorMascota(Long mascotaId) {
        Mascota mascota = buscarMascota(mascotaId);
        controlAcceso.verificarPropietarioOPersonal(mascota.getPropietario().getId());
        auditoria.info("LEER_HISTORIAL usuario={} mascota={}", controlAcceso.idUsuarioActual(), mascotaId);
        return expedienteRepository.findByMascotaIdOrderByFechaDesc(mascotaId).stream()
                .map(ExpedienteResponse::from).toList();
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        ExpedienteMedico registro = expedienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Registro medico", id));
        expedienteRepository.delete(registro);
        auditoria.warn("ELIMINAR_EXPEDIENTE usuario={} registro={}", controlAcceso.idUsuarioActual(), id);
    }

    private Mascota buscarMascota(Long id) {
        return mascotaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Mascota", id));
    }
}
