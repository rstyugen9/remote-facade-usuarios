package com.ejemplo.fachada.servicios;

/** Servicio interno de grano fino: preferencias del usuario. */
public interface ServicioPreferencias {
    Preferencias obtener(long idUsuario);

    void crearPorDefecto(long idUsuario);
}
