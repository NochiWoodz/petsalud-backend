package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

/** Vista publica del usuario: nunca incluye el hash de la contrasena. */
@Relation(collectionRelation = "usuarios", itemRelation = "usuario")
public record UsuarioResponse(
        Long id,
        String email,
        String nombre,
        String apellido,
        String telefono,
        String direccion,
        Rol rol,
        boolean activo,
        LocalDateTime fechaRegistro) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getEmail(), u.getNombre(), u.getApellido(),
                u.getTelefono(), u.getDireccion(), u.getRol(), u.isActivo(), u.getFechaRegistro());
    }
}
