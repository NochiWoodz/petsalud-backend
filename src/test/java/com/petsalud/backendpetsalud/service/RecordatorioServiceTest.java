package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.TipoNotificacion;
import com.petsalud.backendpetsalud.entity.TipoRegistroMedico;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.support.Datos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class RecordatorioServiceTest {

    @Test
    @DisplayName("Notifica a los duenos con controles en los proximos 3 dias y marca el recordatorio como enviado")
    void generaRecordatorios() {
        ExpedienteMedicoRepository repo = mock(ExpedienteMedicoRepository.class);
        NotificacionService notificaciones = mock(NotificacionService.class);
        RecordatorioService servicio = new RecordatorioService(repo, notificaciones, Datos.RELOJ, 3);

        Usuario dueno = Datos.usuario(4L, Rol.CLIENTE);
        ExpedienteMedico registro = ExpedienteMedico.builder().id(1L).mascota(Datos.mascota(1L, dueno))
                .tipo(TipoRegistroMedico.VACUNACION).proximoControl(LocalDate.of(2027, 1, 13)).build();
        LocalDate hoy = LocalDate.of(2027, 1, 11);
        when(repo.findByProximoControlBetweenAndRecordatorioEnviadoFalse(hoy, hoy.plusDays(3)))
                .thenReturn(List.of(registro));

        int enviados = servicio.generarRecordatorios();

        assertThat(enviados).isEqualTo(1);
        assertThat(registro.isRecordatorioEnviado()).isTrue();
        verify(notificaciones).notificar(eq(dueno), eq(TipoNotificacion.RECORDATORIO), contains("Luna"));
    }
}
