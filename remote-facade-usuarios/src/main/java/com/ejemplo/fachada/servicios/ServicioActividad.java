package com.ejemplo.fachada.servicios;

import java.util.List;

/** Servicio interno de grano fino: actividad reciente. */
public interface ServicioActividad {
    List<String> ultimosAccesos(long idUsuario);
}
