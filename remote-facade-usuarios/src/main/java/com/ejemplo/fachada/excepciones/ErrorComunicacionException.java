package com.ejemplo.fachada.excepciones;

/** Fallo de comunicación entre la fachada y un servicio interno (red simulada). */
public class ErrorComunicacionException extends Exception {
    public ErrorComunicacionException(String mensaje) {
        super(mensaje);
    }

    public ErrorComunicacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
