package com.petsalud.backendpetsalud.exception;

/** Demasiados intentos fallidos de login. Se traduce a HTTP 429. */
public class CuentaBloqueadaException extends RuntimeException {

    public CuentaBloqueadaException(long minutosRestantes) {
        super("Cuenta bloqueada temporalmente por intentos fallidos. Intente nuevamente en "
                + minutosRestantes + " minuto(s)");
    }
}
