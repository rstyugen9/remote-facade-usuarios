package com.ejemplo.fachada.cliente;

import com.ejemplo.fachada.dto.PerfilCompletoDto;
import com.ejemplo.fachada.dto.ResultadoRegistroDto;
import com.ejemplo.fachada.dto.SolicitudRegistroDto;
import com.ejemplo.fachada.excepciones.FachadaNoDisponibleException;
import com.ejemplo.fachada.excepciones.UsuarioNoEncontradoException;
import com.ejemplo.fachada.fachada.FachadaUsuarios;

/**
 * Cliente del sistema distribuido. Solo conoce la interfaz FachadaUsuarios:
 * no sabe qué servicios hay detrás, dónde están ni cuántas llamadas se hacen.
 */
public class ClienteUsuarios {

    private final FachadaUsuarios fachada;

    public ClienteUsuarios(FachadaUsuarios fachada) {
        this.fachada = fachada;
    }

    /** Devuelve el perfil o null si no se pudo obtener (ya informó el motivo). */
    public PerfilCompletoDto consultarPerfil(long idUsuario) {
        System.out.println("[Cliente] Solicito el perfil del usuario " + idUsuario + " (1 llamada a la fachada)");
        long inicio = System.nanoTime();
        try {
            PerfilCompletoDto perfil = fachada.consultarPerfilCompleto(idUsuario);
            long milisegundos = (System.nanoTime() - inicio) / 1_000_000;
            System.out.println("[Cliente] Respuesta en " + milisegundos + " ms:");
            System.out.println("          Nombre   : " + perfil.nombre());
            System.out.println("          Correo   : " + perfil.correo());
            System.out.println("          Idioma   : " + perfil.idioma() + " | Tema: " + perfil.tema());
            System.out.println("          Accesos  : " + perfil.ultimosAccesos());
            System.out.println("          Completo : " + (perfil.completo() ? "sí" : "no (respuesta parcial)"));
            perfil.avisos().forEach(aviso -> System.out.println("          AVISO    : " + aviso));
            return perfil;
        } catch (FachadaNoDisponibleException e) {
            System.out.println("[Cliente] Servicio no disponible: " + e.getMessage());
        } catch (UsuarioNoEncontradoException e) {
            System.out.println("[Cliente] Error de negocio: " + e.getMessage());
        }
        return null;
    }

    /** Devuelve el resultado o null si el servicio no estuvo disponible. */
    public ResultadoRegistroDto registrar(String nombre, String correo) {
        System.out.println("[Cliente] Solicito registrar a " + nombre + " (1 llamada a la fachada)");
        try {
            ResultadoRegistroDto resultado = fachada.registrarUsuario(new SolicitudRegistroDto(nombre, correo));
            System.out.println("[Cliente] Resultado: " + (resultado.exitoso() ? "ÉXITO" : "SIN REGISTRAR")
                    + " - " + resultado.mensaje()
                    + (resultado.exitoso() ? " (id " + resultado.idUsuario() + ")" : ""));
            return resultado;
        } catch (FachadaNoDisponibleException e) {
            System.out.println("[Cliente] Servicio no disponible: " + e.getMessage());
            return null;
        }
    }
}
