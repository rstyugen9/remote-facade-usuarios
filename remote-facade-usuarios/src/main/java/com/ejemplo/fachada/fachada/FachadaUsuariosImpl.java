package com.ejemplo.fachada.fachada;

import com.ejemplo.fachada.dto.PerfilCompletoDto;
import com.ejemplo.fachada.dto.ResultadoRegistroDto;
import com.ejemplo.fachada.dto.SolicitudRegistroDto;
import com.ejemplo.fachada.excepciones.ErrorComunicacionException;
import com.ejemplo.fachada.excepciones.FachadaNoDisponibleException;
import com.ejemplo.fachada.servicios.DatosCuenta;
import com.ejemplo.fachada.servicios.Preferencias;
import com.ejemplo.fachada.servicios.ServicioActividad;
import com.ejemplo.fachada.servicios.ServicioCuentas;
import com.ejemplo.fachada.servicios.ServicioPreferencias;
import com.ejemplo.fachada.simulacion.CanalRemotoSimulado;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Implementación de la fachada. Solo coordina y adapta: no contiene reglas de negocio
 * (esas viven en los servicios). Cada llamada interna pasa por un canal que simula la red.
 *
 * Política de fallos:
 *  - Servicio crítico (cuentas): si falla tras el reintento, error claro al cliente.
 *  - Servicios no críticos (preferencias, actividad): respuesta parcial con avisos.
 *  - Lecturas e idempotentes: 1 reintento. Creación de cuenta (no idempotente): sin reintento.
 *  - Registro parcial (cuenta creada, preferencias fallan): compensación eliminando la cuenta.
 */
public class FachadaUsuariosImpl implements FachadaUsuarios {

    private static final int REINTENTOS = 1;
    private static final Preferencias PREFERENCIAS_POR_DEFECTO = new Preferencias("es", "claro");

    private final ServicioCuentas servicioCuentas;
    private final CanalRemotoSimulado canalCuentas;
    private final ServicioPreferencias servicioPreferencias;
    private final CanalRemotoSimulado canalPreferencias;
    private final ServicioActividad servicioActividad;
    private final CanalRemotoSimulado canalActividad;

    public FachadaUsuariosImpl(ServicioCuentas servicioCuentas, CanalRemotoSimulado canalCuentas,
                               ServicioPreferencias servicioPreferencias, CanalRemotoSimulado canalPreferencias,
                               ServicioActividad servicioActividad, CanalRemotoSimulado canalActividad) {
        this.servicioCuentas = servicioCuentas;
        this.canalCuentas = canalCuentas;
        this.servicioPreferencias = servicioPreferencias;
        this.canalPreferencias = canalPreferencias;
        this.servicioActividad = servicioActividad;
        this.canalActividad = canalActividad;
    }

    @Override
    public PerfilCompletoDto consultarPerfilCompleto(long idUsuario) throws FachadaNoDisponibleException {
        registrar("Consultando perfil completo del usuario " + idUsuario + "...");

        DatosCuenta cuenta;
        try {
            cuenta = llamar(canalCuentas, "consultar cuenta",
                    () -> servicioCuentas.buscar(idUsuario), REINTENTOS);
        } catch (ErrorComunicacionException e) {
            throw new FachadaNoDisponibleException(
                    "No fue posible consultar el perfil en este momento. Intente de nuevo más tarde.", e);
        }

        List<String> avisos = new ArrayList<>();

        Preferencias preferencias;
        try {
            preferencias = llamar(canalPreferencias, "consultar preferencias",
                    () -> servicioPreferencias.obtener(idUsuario), REINTENTOS);
        } catch (ErrorComunicacionException e) {
            preferencias = PREFERENCIAS_POR_DEFECTO;
            avisos.add("Preferencias no disponibles: se muestran valores por defecto.");
        }

        List<String> accesos;
        try {
            accesos = llamar(canalActividad, "consultar actividad",
                    () -> servicioActividad.ultimosAccesos(idUsuario), REINTENTOS);
        } catch (ErrorComunicacionException e) {
            accesos = List.of();
            avisos.add("Actividad reciente no disponible por el momento.");
        }

        return new PerfilCompletoDto(cuenta.id(), cuenta.nombre(), cuenta.correo(),
                preferencias.idioma(), preferencias.tema(), accesos, avisos.isEmpty(), avisos);
    }

    @Override
    public ResultadoRegistroDto registrarUsuario(SolicitudRegistroDto solicitud)
            throws FachadaNoDisponibleException {
        registrar("Registrando usuario " + solicitud.correo() + "...");

        long idNuevo;
        try {
            // La creación no es idempotente: sin reintentos para no duplicar cuentas.
            idNuevo = llamar(canalCuentas, "crear cuenta",
                    () -> servicioCuentas.crear(solicitud.nombre(), solicitud.correo()), 0);
        } catch (ErrorComunicacionException e) {
            throw new FachadaNoDisponibleException(
                    "No fue posible completar el registro en este momento. Intente de nuevo más tarde.", e);
        } catch (IllegalArgumentException e) {
            return new ResultadoRegistroDto(0, false, e.getMessage());
        }

        final long id = idNuevo;
        try {
            llamar(canalPreferencias, "crear preferencias", () -> {
                servicioPreferencias.crearPorDefecto(id);
                return null;
            }, REINTENTOS);
        } catch (ErrorComunicacionException e) {
            registrar("Compensación: se elimina la cuenta " + id + " para no dejar un registro a medias.");
            try {
                llamar(canalCuentas, "eliminar cuenta (compensación)", () -> {
                    servicioCuentas.eliminar(id);
                    return null;
                }, REINTENTOS);
            } catch (ErrorComunicacionException e2) {
                registrar("ALERTA: no se pudo revertir la cuenta " + id + "; requiere revisión manual.");
            }
            return new ResultadoRegistroDto(0, false,
                    "No se pudo completar el registro; la operación fue revertida. Intente más tarde.");
        }
        return new ResultadoRegistroDto(id, true, "Usuario registrado correctamente.");
    }

    /** Llama a un servicio a través de su canal, con reintentos ante fallos de comunicación. */
    private <T> T llamar(CanalRemotoSimulado canal, String operacion, Callable<T> llamada, int reintentos)
            throws ErrorComunicacionException {
        int intento = 0;
        while (true) {
            try {
                return canal.invocar(llamada);
            } catch (ErrorComunicacionException e) {
                if (intento >= reintentos) {
                    registrar("Falló '" + operacion + "' tras " + (intento + 1) + " intento(s): " + e.getMessage());
                    throw e;
                }
                intento++;
                registrar("Fallo en '" + operacion + "' (" + e.getMessage() + "). Reintento "
                        + intento + " de " + reintentos + ".");
            }
        }
    }

    private void registrar(String mensaje) {
        System.out.println("   [Fachada] " + mensaje);
    }
}
