package com.ejemplo.fachada.dto;

import java.util.List;

/** Resultado de grano grueso: reúne datos de tres servicios en una sola respuesta. */
public record PerfilCompletoDto(
        long idUsuario,
        String nombre,
        String correo,
        String idioma,
        String tema,
        List<String> ultimosAccesos,
        boolean completo,
        List<String> avisos) {
}
