package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.CitaRequest;
import com.petsalud.backendpetsalud.dto.CitaResponse;
import com.petsalud.backendpetsalud.dto.DisponibilidadResponse;
import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Agendamiento de citas segun disponibilidad.
 * Reglas: bloques de 30 minutos entre 09:00 y 17:30, solo en el futuro, con un
 * usuario de rol VETERINARIO y sin doble reserva del mismo bloque.
 */
@Service
@Transactional(readOnly = true)
public class CitaServiceImpl implements CitaService {

    static final LocalTime HORA_APERTURA = LocalTime.of(9, 0);
    static final LocalTime ULTIMO_BLOQUE = LocalTime.of(17, 30);
    static final int MINUTOS_BLOQUE = 30;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final CitaRepository citaRepository;
    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;
    private final RecompensaService recompensaService;
    private final ControlAcceso controlAcceso;
    private final Clock clock;
    private final int puntosPorCita;

    public CitaServiceImpl(CitaRepository citaRepository, MascotaRepository mascotaRepository,
                           UsuarioRepository usuarioRepository, NotificacionService notificacionService,
                           RecompensaService recompensaService, ControlAcceso controlAcceso, Clock clock,
                           @Value("${petsalud.negocio.puntos-por-cita:50}") int puntosPorCita) {
        this.citaRepository = citaRepository;
        this.mascotaRepository = mascotaRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacionService = notificacionService;
        this.recompensaService = recompensaService;
        this.controlAcceso = controlAcceso;
        this.clock = clock;
        this.puntosPorCita = puntosPorCita;
    }

    @Override
    @Transactional
    public CitaResponse agendar(CitaRequest request) {
        Mascota mascota = mascotaRepository.findById(request.mascotaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Mascota", request.mascotaId()));
        // Un cliente solo puede agendar para sus propias mascotas
        controlAcceso.verificarPropietarioOPersonal(mascota.getPropietario().getId());

        Usuario veterinario = buscarVeterinario(request.veterinarioId());
        LocalDateTime fechaHora = request.fechaHora().withSecond(0).withNano(0);
        validarBloqueHorario(fechaHora);

        if (citaRepository.existsByVeterinarioIdAndFechaHoraAndEstadoNot(
                veterinario.getId(), fechaHora, EstadoCita.CANCELADA)) {
            throw new ReglaNegocioException("El veterinario no tiene disponibilidad en ese horario");
        }

        Cita cita = citaRepository.save(Cita.builder()
                .mascota(mascota)
                .veterinario(veterinario)
                .fechaHora(fechaHora)
                .motivo(request.motivo().trim())
                .estado(EstadoCita.AGENDADA)
                .fechaCreacion(LocalDateTime.now(clock))
                .build());

        notificacionService.notificar(mascota.getPropietario(), TipoNotificacion.CITA,
                "Cita agendada para " + mascota.getNombre() + " el " + FORMATO.format(fechaHora)
                        + " con " + veterinario.getNombreCompleto());
        return CitaResponse.from(cita);
    }

    @Override
    public CitaResponse obtener(Long id) {
        Cita cita = buscar(id);
        verificarAccesoCita(cita);
        return CitaResponse.from(cita);
    }

    /**
     * Cambio de estado por el veterinario asignado o un administrador.
     * Al completar la cita se abonan puntos de fidelizacion al dueno.
     */
    @Override
    @Transactional
    public CitaResponse cambiarEstado(Long id, EstadoCita nuevoEstado) {
        Cita cita = buscar(id);
        if (!controlAcceso.esAdmin() && !cita.getVeterinario().getId().equals(controlAcceso.idUsuarioActual())) {
            throw new AccessDeniedException("Solo el veterinario asignado puede modificar la cita");
        }
        if (cita.getEstado().esFinal()) {
            throw new ReglaNegocioException("La cita ya esta " + cita.getEstado() + " y no admite cambios");
        }
        cita.setEstado(nuevoEstado);
        if (nuevoEstado == EstadoCita.COMPLETADA) {
            recompensaService.otorgarPuntos(cita.getMascota().getPropietario(), puntosPorCita,
                    "Atencion veterinaria completada (cita #" + cita.getId() + ")");
        }
        return CitaResponse.from(cita);
    }

    /**
     * Cancelacion logica: la cita se conserva con estado CANCELADA para mantener
     * la trazabilidad (el proyecto base la eliminaba fisicamente).
     */
    @Override
    @Transactional
    public CitaResponse cancelar(Long id) {
        Cita cita = buscar(id);
        verificarAccesoCita(cita);
        if (cita.getEstado().esFinal()) {
            throw new ReglaNegocioException("La cita ya esta " + cita.getEstado());
        }
        cita.setEstado(EstadoCita.CANCELADA);
        notificacionService.notificar(cita.getMascota().getPropietario(), TipoNotificacion.CITA,
                "Se cancelo la cita de " + cita.getMascota().getNombre() + " del " + FORMATO.format(cita.getFechaHora()));
        return CitaResponse.from(cita);
    }

    @Override
    public List<CitaResponse> listarPorMascota(Long mascotaId) {
        Mascota mascota = mascotaRepository.findById(mascotaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mascota", mascotaId));
        controlAcceso.verificarPropietarioOPersonal(mascota.getPropietario().getId());
        return citaRepository.findByMascotaIdOrderByFechaHoraDesc(mascotaId).stream().map(CitaResponse::from).toList();
    }

    @Override
    public List<CitaResponse> listarPorVeterinario(Long veterinarioId) {
        if (!controlAcceso.esAdmin() && !controlAcceso.idUsuarioActual().equals(veterinarioId)) {
            throw new AccessDeniedException("Solo puede consultar su propia agenda");
        }
        return citaRepository.findByVeterinarioIdOrderByFechaHoraAsc(veterinarioId).stream()
                .map(CitaResponse::from).toList();
    }

    @Override
    public List<CitaResponse> listarEntreFechas(LocalDateTime inicio, LocalDateTime fin) {
        if (!inicio.isBefore(fin)) {
            throw new ReglaNegocioException("La fecha de inicio debe ser anterior a la fecha de fin");
        }
        return citaRepository.findByFechaHoraBetweenOrderByFechaHoraAsc(inicio, fin).stream()
                .map(CitaResponse::from).toList();
    }

    /** Bloques libres de un veterinario en una fecha (excluye los ya pasados). */
    @Override
    public DisponibilidadResponse disponibilidad(Long veterinarioId, LocalDate fecha) {
        Usuario veterinario = buscarVeterinario(veterinarioId);
        LocalDateTime ahora = LocalDateTime.now(clock);

        Set<LocalTime> ocupados = citaRepository.findByVeterinarioIdAndFechaHoraBetweenAndEstadoNot(
                        veterinarioId, fecha.atTime(HORA_APERTURA), fecha.atTime(ULTIMO_BLOQUE), EstadoCita.CANCELADA)
                .stream().map(c -> c.getFechaHora().toLocalTime()).collect(Collectors.toSet());

        List<LocalTime> libres = new ArrayList<>();
        for (LocalTime t = HORA_APERTURA; !t.isAfter(ULTIMO_BLOQUE); t = t.plusMinutes(MINUTOS_BLOQUE)) {
            if (!ocupados.contains(t) && fecha.atTime(t).isAfter(ahora)) {
                libres.add(t);
            }
        }
        return new DisponibilidadResponse(veterinarioId, veterinario.getNombreCompleto(), fecha, libres);
    }

    // ----------------------------------------------------------------- helpers

    void validarBloqueHorario(LocalDateTime fechaHora) {
        if (!fechaHora.isAfter(LocalDateTime.now(clock))) {
            throw new ReglaNegocioException("La cita debe agendarse en una fecha futura");
        }
        LocalTime hora = fechaHora.toLocalTime();
        if (hora.isBefore(HORA_APERTURA) || hora.isAfter(ULTIMO_BLOQUE) || hora.getMinute() % MINUTOS_BLOQUE != 0) {
            throw new ReglaNegocioException("Horario fuera de atencion: bloques de 30 minutos entre 09:00 y 17:30");
        }
        if (fechaHora.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ReglaNegocioException("La clinica no atiende los domingos");
        }
    }

    private Usuario buscarVeterinario(Long id) {
        Usuario vet = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Veterinario", id));
        if (vet.getRol() != Rol.VETERINARIO || !vet.isActivo()) {
            throw new ReglaNegocioException("El usuario indicado no es un veterinario activo");
        }
        return vet;
    }

    /** Acceden: el dueno de la mascota, el veterinario asignado o un administrador. */
    private void verificarAccesoCita(Cita cita) {
        Long actual = controlAcceso.idUsuarioActual();
        boolean esDueno = cita.getMascota().getPropietario().getId().equals(actual);
        boolean esVetAsignado = cita.getVeterinario().getId().equals(actual);
        if (!esDueno && !esVetAsignado && !controlAcceso.esAdmin()) {
            throw new AccessDeniedException("No tiene acceso a esta cita");
        }
    }

    private Cita buscar(Long id) {
        return citaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cita", id));
    }
}
