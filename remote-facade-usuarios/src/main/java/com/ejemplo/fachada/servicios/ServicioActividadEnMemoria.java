package com.ejemplo.fachada.servicios;

import java.util.List;
import java.util.Map;

public class ServicioActividadEnMemoria implements ServicioActividad {

    private final Map<Long, List<String>> accesos = Map.of(
            1L, List.of("10/12/2026 08:15 inicio de sesión",
                    "09/12/2026 19:40 cambio de contraseña",
                    "08/12/2026 07:55 inicio de sesión"),
            2L, List.of("11/12/2026 09:02 inicio de sesión"));

    @Override
    public List<String> ultimosAccesos(long idUsuario) {
        return accesos.getOrDefault(idUsuario, List.of());
    }
}
