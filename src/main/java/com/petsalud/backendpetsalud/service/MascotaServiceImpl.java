package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.MascotaRequest;
import com.petsalud.backendpetsalud.dto.MascotaResponse;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MascotaServiceImpl implements MascotaService {

    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CitaRepository citaRepository;
    private final ExpedienteMedicoRepository expedienteRepository;
    private final ControlAcceso controlAcceso;

    public MascotaServiceImpl(MascotaRepository mascotaRepository, UsuarioRepository usuarioRepository,
                              CitaRepository citaRepository, ExpedienteMedicoRepository expedienteRepository,
                              ControlAcceso controlAcceso) {
        this.mascotaRepository = mascotaRepository;
        this.usuarioRepository = usuarioRepository;
        this.citaRepository = citaRepository;
        this.expedienteRepository = expedienteRepository;
        this.controlAcceso = controlAcceso;
    }

    /**
     * Un cliente siempre registra la mascota a su nombre (se ignora cualquier
     * propietarioId distinto). El personal de la clinica debe indicar el cliente.
     */
    @Override
    @Transactional
    public MascotaResponse registrar(MascotaRequest request) {
        Long propietarioId;
        if (controlAcceso.esPersonalClinico()) {
            if (request.propietarioId() == null) {
                throw new ReglaNegocioException("Debe indicar el propietarioId del cliente");
            }
            propietarioId = request.propietarioId();
        } else {
            propietarioId = controlAcceso.idUsuarioActual();
        }
        Usuario propietario = usuarioRepository.findById(propietarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Propietario", propietarioId));
        if (propietario.getRol() != Rol.CLIENTE) {
            throw new ReglaNegocioException("El propietario debe ser un cliente");
        }
        Mascota mascota = Mascota.builder().propietario(propietario).build();
        copiarDatos(request, mascota);
        return MascotaResponse.from(mascotaRepository.save(mascota));
    }

    @Override
    public MascotaResponse obtener(Long id) {
        Mascota mascota = buscarConAcceso(id);
        return MascotaResponse.from(mascota);
    }

    @Override
    @Transactional
    public MascotaResponse actualizar(Long id, MascotaRequest request) {
        Mascota mascota = buscarConAcceso(id);
        copiarDatos(request, mascota);
        return MascotaResponse.from(mascota);
    }

    /**
     * El historial clinico debe conservarse: no se elimina una mascota con citas o
     * registros medicos (el proyecto base los borraba en cascada).
     */
    @Override
    @Transactional
    public void eliminar(Long id) {
        Mascota mascota = buscarConAcceso(id);
        if (citaRepository.existsByMascotaId(id) || expedienteRepository.existsByMascotaId(id)) {
            throw new ReglaNegocioException("La mascota tiene historial clinico y no puede eliminarse");
        }
        mascotaRepository.delete(mascota);
    }

    @Override
    public List<MascotaResponse> listarPorPropietario(Long propietarioId) {
        controlAcceso.verificarPropietarioOPersonal(propietarioId);
        return mascotaRepository.findByPropietarioId(propietarioId).stream().map(MascotaResponse::from).toList();
    }

    @Override
    public List<MascotaResponse> listarTodas() {
        return mascotaRepository.findAll().stream().map(MascotaResponse::from).toList();
    }

    private Mascota buscarConAcceso(Long id) {
        Mascota mascota = mascotaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mascota", id));
        controlAcceso.verificarPropietarioOPersonal(mascota.getPropietario().getId());
        return mascota;
    }

    private static void copiarDatos(MascotaRequest request, Mascota mascota) {
        mascota.setNombre(request.nombre().trim());
        mascota.setEspecie(request.especie().trim());
        mascota.setRaza(request.raza());
        mascota.setFechaNacimiento(request.fechaNacimiento());
        mascota.setSexo(request.sexo());
    }
}
