package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.entity.Rol;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Autorizacion a nivel de recurso (propiedad del dato).
 * <p>
 * Los roles se controlan con @PreAuthorize, pero eso no basta: un CLIENTE no debe
 * poder leer la mascota o el historial de otro cliente cambiando el id en la URL
 * (IDOR / OWASP A01 - Broken Access Control). Esta clase centraliza esas verificaciones.
 */
@Component
public class ControlAcceso {

    public UsuarioDetails usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioDetails usuario)) {
            throw new AuthenticationCredentialsNotFoundException("Usuario no autenticado");
        }
        return usuario;
    }

    public Long idUsuarioActual() {
        return usuarioActual().getId();
    }

    public boolean tieneRol(Rol rol) {
        return usuarioActual().getRol() == rol;
    }

    public boolean esAdmin() {
        return tieneRol(Rol.ADMIN);
    }

    /** Veterinarios y administrativos: personal de la clinica con acceso clinico. */
    public boolean esPersonalClinico() {
        Rol rol = usuarioActual().getRol();
        return rol == Rol.VETERINARIO || rol == Rol.ADMIN;
    }

    /** El recurso pertenece al usuario actual, o el usuario es personal de la clinica. */
    public void verificarPropietarioOPersonal(Long propietarioId) {
        if (!esPersonalClinico() && !idUsuarioActual().equals(propietarioId)) {
            throw new AccessDeniedException("El recurso pertenece a otro usuario");
        }
    }

    /** Solo el propio usuario o un administrador. */
    public void verificarMismoUsuarioOAdmin(Long usuarioId) {
        if (!esAdmin() && !idUsuarioActual().equals(usuarioId)) {
            throw new AccessDeniedException("Solo el titular o un administrador pueden acceder");
        }
    }
}
