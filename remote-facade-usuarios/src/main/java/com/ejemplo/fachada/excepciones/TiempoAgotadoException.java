package com.ejemplo.fachada.excepciones;

/** El servicio interno no respondió dentro del tiempo máximo permitido. */
public class TiempoAgotadoException extends ErrorComunicacionException {
    public TiempoAgotadoException(String mensaje) {
        super(mensaje);
    }
}
