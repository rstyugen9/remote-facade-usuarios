package com.ejemplo.fachada.servicios;

import com.ejemplo.fachada.excepciones.UsuarioNoEncontradoException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ServicioCuentasEnMemoria implements ServicioCuentas {

    private final Map<Long, DatosCuenta> cuentas = new ConcurrentHashMap<>();
    private final AtomicLong siguienteId = new AtomicLong(1);

    public ServicioCuentasEnMemoria() {
        crear("Ana Torres", "ana.torres@ejemplo.com");
        crear("Luis Pérez", "luis.perez@ejemplo.com");
    }

    @Override
    public DatosCuenta buscar(long idUsuario) {
        DatosCuenta cuenta = cuentas.get(idUsuario);
        if (cuenta == null) {
            throw new UsuarioNoEncontradoException(idUsuario);
        }
        return cuenta;
    }

    @Override
    public long crear(String nombre, String correo) {
        if (nombre == null || nombre.isBlank() || correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El nombre y el correo son obligatorios.");
        }
        boolean repetido = cuentas.values().stream().anyMatch(c -> c.correo().equalsIgnoreCase(correo));
        if (repetido) {
            throw new IllegalArgumentException("Ya existe una cuenta con el correo " + correo + ".");
        }
        long id = siguienteId.getAndIncrement();
        cuentas.put(id, new DatosCuenta(id, nombre, correo, true));
        return id;
    }

    @Override
    public void eliminar(long idUsuario) {
        cuentas.remove(idUsuario);
    }

    /** Solo para verificar la demostración. */
    public int cantidadCuentas() {
        return cuentas.size();
    }
}
