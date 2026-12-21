package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ActualizarUsuarioRequest;
import com.petsalud.backendpetsalud.dto.CrearUsuarioRequest;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import com.petsalud.backendpetsalud.entity.Rol;

import java.util.List;

public interface UsuarioService {

    UsuarioResponse crear(CrearUsuarioRequest request);

    UsuarioResponse obtener(Long id);

    UsuarioResponse obtenerActual();

    UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest request);

    void desactivar(Long id);

    List<UsuarioResponse> listar(Rol rol);
}
