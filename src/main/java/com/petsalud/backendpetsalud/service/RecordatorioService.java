package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.TipoNotificacion;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Automatiza los recordatorios de controles medicos, vacunas y desparasitaciones.
 * Una tarea programada revisa diariamente los registros cuyo proximo control
 * esta dentro de la ventana de anticipacion y notifica al dueno una sola vez.
 */
@Service
public class RecordatorioService {

    private static final Logger log = LoggerFactory.getLogger(RecordatorioService.class);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final ExpedienteMedicoRepository expedienteRepository;
    private final NotificacionService notificacionService;
    private final Clock clock;
    private final int diasAnticipacion;

    public RecordatorioService(ExpedienteMedicoRepository expedienteRepository,
                               NotificacionService notificacionService, Clock clock,
                               @Value("${petsalud.negocio.dias-anticipacion-recordatorio}") int diasAnticipacion) {
        this.expedienteRepository = expedienteRepository;
        this.notificacionService = notificacionService;
        this.clock = clock;
        this.diasAnticipacion = diasAnticipacion;
    }

    @Scheduled(cron = "${petsalud.negocio.cron-recordatorios}", zone = "America/Santiago")
    @Transactional
    public void tareaProgramada() {
        int enviados = generarRecordatorios();
        log.info("Tarea de recordatorios ejecutada: {} recordatorio(s) enviado(s)", enviados);
    }

    @Transactional
    public int generarRecordatorios() {
        LocalDate hoy = LocalDate.now(clock);
        List<ExpedienteMedico> pendientes = expedienteRepository
                .findByProximoControlBetweenAndRecordatorioEnviadoFalse(hoy, hoy.plusDays(diasAnticipacion));

        for (ExpedienteMedico registro : pendientes) {
            String mensaje = "Recordatorio: " + registro.getMascota().getNombre() + " tiene un control de "
                    + registro.getTipo().name().toLowerCase() + " el " + FORMATO.format(registro.getProximoControl())
                    + ". Agende su hora en PetSalud.";
            notificacionService.notificar(registro.getMascota().getPropietario(), TipoNotificacion.RECORDATORIO, mensaje);
            registro.setRecordatorioEnviado(true);
        }
        return pendientes.size();
    }
}
