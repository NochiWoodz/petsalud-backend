package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.LoginRequest;
import com.petsalud.backendpetsalud.dto.RegistroRequest;
import com.petsalud.backendpetsalud.dto.TokenResponse;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;

public interface AuthService {

    TokenResponse login(LoginRequest request);

    UsuarioResponse registrarCliente(RegistroRequest request);
}
