package com.ejemplo.fachada.servicios;

import com.ejemplo.fachada.excepciones.UsuarioNoEncontradoException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServicioPreferenciasEnMemoria implements ServicioPreferencias {

    private final Map<Long, Preferencias> preferencias = new ConcurrentHashMap<>();

    public ServicioPreferenciasEnMemoria() {
        preferencias.put(1L, new Preferencias("es", "oscuro"));
        preferencias.put(2L, new Preferencias("en", "claro"));
    }

    @Override
    public Preferencias obtener(long idUsuario) {
        Preferencias encontradas = preferencias.get(idUsuario);
        if (encontradas == null) {
            throw new UsuarioNoEncontradoException(idUsuario);
        }
        return encontradas;
    }

    @Override
    public void crearPorDefecto(long idUsuario) {
        preferencias.put(idUsuario, new Preferencias("es", "claro"));
    }
}
