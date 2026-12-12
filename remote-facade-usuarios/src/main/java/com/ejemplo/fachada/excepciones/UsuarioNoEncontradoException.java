package com.ejemplo.fachada.excepciones;

/** Error de negocio (no de red): el usuario consultado no existe. */
public class UsuarioNoEncontradoException extends RuntimeException {
    public UsuarioNoEncontradoException(long idUsuario) {
        super("No existe un usuario con id " + idUsuario);
    }
}
