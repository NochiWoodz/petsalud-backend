package com.petsalud.backendpetsalud.exception;

/** Violacion de una regla de negocio (stock insuficiente, horario ocupado, etc.). Se traduce a HTTP 422. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
