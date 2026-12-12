package com.ejemplo.fachada.fachada;

import com.ejemplo.fachada.dto.PerfilCompletoDto;
import com.ejemplo.fachada.dto.ResultadoRegistroDto;
import com.ejemplo.fachada.dto.SolicitudRegistroDto;
import com.ejemplo.fachada.excepciones.FachadaNoDisponibleException;
import com.ejemplo.fachada.excepciones.UsuarioNoEncontradoException;

/**
 * Remote Facade: única interfaz que conoce el cliente.
 * Operaciones de negocio de grano grueso; el cliente no sabe cuántos servicios hay
 * detrás, dónde están ni cómo se llaman.
 */
public interface FachadaUsuarios {

    /** Una sola llamada que reúne cuenta, preferencias y actividad reciente. */
    PerfilCompletoDto consultarPerfilCompleto(long idUsuario)
            throws FachadaNoDisponibleException, UsuarioNoEncontradoException;

    /** Una sola llamada que crea la cuenta y sus preferencias iniciales. */
    ResultadoRegistroDto registrarUsuario(SolicitudRegistroDto solicitud)
            throws FachadaNoDisponibleException;
}
