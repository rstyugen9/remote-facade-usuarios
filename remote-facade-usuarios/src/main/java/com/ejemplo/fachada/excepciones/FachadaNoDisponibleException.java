package com.ejemplo.fachada.excepciones;

/**
 * Error que ve el cliente cuando la fachada no puede completar la operación.
 * Equivale a una RemoteException: no revela qué servicio interno falló ni dónde está.
 */
public class FachadaNoDisponibleException extends Exception {
    public FachadaNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
