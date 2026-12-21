package com.petsalud.backendpetsalud.exception;

/** Se traduce a HTTP 409. */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
