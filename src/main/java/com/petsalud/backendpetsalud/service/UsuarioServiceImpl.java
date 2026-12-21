package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ActualizarUsuarioRequest;
import com.petsalud.backendpetsalud.dto.CrearUsuarioRequest;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.RecursoDuplicadoException;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ControlAcceso controlAcceso;
    private final Clock clock;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                              ControlAcceso controlAcceso, Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.controlAcceso = controlAcceso;
        this.clock = clock;
    }

    @Override
    @Transactional
    public UsuarioResponse crear(CrearUsuarioRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new RecursoDuplicadoException("El email ya esta registrado");
        }
        Usuario usuario = Usuario.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .nombre(request.nombre().trim())
                .apellido(request.apellido())
                .telefono(request.telefono())
                .direccion(request.direccion())
                .rol(request.rol())
                .activo(true)
                .fechaRegistro(LocalDateTime.now(clock))
                .build();
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioResponse obtener(Long id) {
        controlAcceso.verificarMismoUsuarioOAdmin(id);
        return UsuarioResponse.from(buscar(id));
    }

    @Override
    public UsuarioResponse obtenerActual() {
        return UsuarioResponse.from(buscar(controlAcceso.idUsuarioActual()));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest request) {
        controlAcceso.verificarMismoUsuarioOAdmin(id);
        Usuario usuario = buscar(id);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido());
        usuario.setTelefono(request.telefono());
        usuario.setDireccion(request.direccion());
        return UsuarioResponse.from(usuario);
    }

    /**
     * Borrado logico: se conserva el registro porque tiene historial clinico y de
     * compras asociado; el usuario pierde inmediatamente la capacidad de autenticarse.
     */
    @Override
    @Transactional
    public void desactivar(Long id) {
        if (controlAcceso.idUsuarioActual().equals(id)) {
            throw new ReglaNegocioException("Un administrador no puede desactivar su propia cuenta");
        }
        buscar(id).setActivo(false);
    }

    @Override
    public List<UsuarioResponse> listar(Rol rol) {
        List<Usuario> usuarios = rol == null ? usuarioRepository.findAll() : usuarioRepository.findByRolAndActivoTrue(rol);
        return usuarios.stream().map(UsuarioResponse::from).toList();
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }
}
