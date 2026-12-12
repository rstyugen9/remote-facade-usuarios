package com.ejemplo.fachada.servicios;

/** Servicio interno de grano fino: datos básicos de la cuenta. */
public interface ServicioCuentas {
    DatosCuenta buscar(long idUsuario);

    long crear(String nombre, String correo);

    void eliminar(long idUsuario);
}
