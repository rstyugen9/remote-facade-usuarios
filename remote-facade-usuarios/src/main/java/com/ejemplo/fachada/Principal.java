package com.ejemplo.fachada;

import com.ejemplo.fachada.cliente.ClienteUsuarios;
import com.ejemplo.fachada.dto.PerfilCompletoDto;
import com.ejemplo.fachada.dto.ResultadoRegistroDto;
import com.ejemplo.fachada.fachada.FachadaUsuarios;
import com.ejemplo.fachada.fachada.FachadaUsuariosImpl;
import com.ejemplo.fachada.servicios.ServicioActividadEnMemoria;
import com.ejemplo.fachada.servicios.ServicioCuentasEnMemoria;
import com.ejemplo.fachada.servicios.ServicioPreferenciasEnMemoria;
import com.ejemplo.fachada.simulacion.CanalRemotoSimulado;

/**
 * Ensambla el "sistema distribuido" simulado y ejecuta los escenarios de la demostración.
 * Aquí (y solo aquí) se conocen las clases concretas; el cliente solo recibe la interfaz.
 */
public class Principal {

    private static int fallos = 0;

    public static void main(String[] args) {
        // Servicios internos y canales simulados (latencia base 30 ms, tiempo máximo 250 ms)
        ServicioCuentasEnMemoria cuentas = new ServicioCuentasEnMemoria();
        ServicioPreferenciasEnMemoria preferencias = new ServicioPreferenciasEnMemoria();
        ServicioActividadEnMemoria actividad = new ServicioActividadEnMemoria();
        CanalRemotoSimulado canalCuentas = new CanalRemotoSimulado("cuentas", 30, 250);
        CanalRemotoSimulado canalPreferencias = new CanalRemotoSimulado("preferencias", 30, 250);
        CanalRemotoSimulado canalActividad = new CanalRemotoSimulado("actividad", 30, 250);

        FachadaUsuarios fachada = new FachadaUsuariosImpl(
                cuentas, canalCuentas, preferencias, canalPreferencias, actividad, canalActividad);
        ClienteUsuarios cliente = new ClienteUsuarios(fachada);

        // ---------------------------------------------------------------
        titulo("Escenario 1: consulta normal (1 llamada del cliente, varias internas)");
        PerfilCompletoDto perfil = cliente.consultarPerfil(1);
        int internas = canalCuentas.getLlamadasRealizadas() + canalPreferencias.getLlamadasRealizadas()
                + canalActividad.getLlamadasRealizadas();
        System.out.println("   >> Llamadas del cliente: 1 | llamadas internas coordinadas por la fachada: " + internas);
        verificar("el perfil es completo y coordina 3 servicios",
                perfil != null && perfil.completo() && internas == 3 && "Ana Torres".equals(perfil.nombre()));

        // ---------------------------------------------------------------
        reiniciar(canalCuentas, canalPreferencias, canalActividad);
        titulo("Escenario 2: fallo transitorio de comunicación (se recupera con reintento)");
        canalPreferencias.programarFallos(1);
        perfil = cliente.consultarPerfil(1);
        verificar("el reintento recupera la respuesta completa",
                perfil != null && perfil.completo() && canalPreferencias.getLlamadasRealizadas() == 2);

        // ---------------------------------------------------------------
        reiniciar(canalCuentas, canalPreferencias, canalActividad);
        titulo("Escenario 3: demora excesiva en un servicio no crítico (tiempo agotado, respuesta parcial)");
        canalActividad.establecerLatenciaMs(800);
        perfil = cliente.consultarPerfil(1);
        verificar("responde con datos parciales y avisos, sin bloquearse",
                perfil != null && !perfil.completo() && perfil.ultimosAccesos().isEmpty()
                        && !perfil.avisos().isEmpty() && "Ana Torres".equals(perfil.nombre()));

        // ---------------------------------------------------------------
        reiniciar(canalCuentas, canalPreferencias, canalActividad);
        titulo("Escenario 4: servicio crítico (cuentas) caído: error claro, sin llamadas innecesarias");
        canalCuentas.programarFallos(5);
        perfil = cliente.consultarPerfil(1);
        verificar("el cliente recibe un error claro y no se consultan los demás servicios",
                perfil == null && canalPreferencias.getLlamadasRealizadas() == 0
                        && canalActividad.getLlamadasRealizadas() == 0);

        // ---------------------------------------------------------------
        reiniciar(canalCuentas, canalPreferencias, canalActividad);
        titulo("Escenario 5: error de negocio (usuario inexistente) distinto de un error de red");
        perfil = cliente.consultarPerfil(99);
        verificar("el error de negocio llega al cliente sin reintentos", perfil == null
                && canalCuentas.getLlamadasRealizadas() == 1);

        // ---------------------------------------------------------------
        reiniciar(canalCuentas, canalPreferencias, canalActividad);
        titulo("Escenario 6: registro exitoso (coordina cuentas y preferencias)");
        ResultadoRegistroDto registro = cliente.registrar("María Gómez", "maria.gomez@ejemplo.com");
        verificar("el registro se completa y hay 3 cuentas", registro != null && registro.exitoso()
                && cuentas.cantidadCuentas() == 3);
        perfil = cliente.consultarPerfil(registro != null ? registro.idUsuario() : -1);
        verificar("el nuevo usuario ya tiene perfil completo", perfil != null && perfil.completo());

        // ---------------------------------------------------------------
        reiniciar(canalCuentas, canalPreferencias, canalActividad);
        titulo("Escenario 7: fallo a mitad del registro (compensación para no dejar datos a medias)");
        canalPreferencias.programarFallos(5);
        registro = cliente.registrar("Carlos Ruiz", "carlos.ruiz@ejemplo.com");
        verificar("el registro se revierte y las cuentas siguen siendo 3",
                registro != null && !registro.exitoso() && cuentas.cantidadCuentas() == 3);

        // ---------------------------------------------------------------
        System.out.println();
        if (fallos == 0) {
            System.out.println("RESULTADO: todas las verificaciones fueron correctas.");
        } else {
            System.out.println("RESULTADO: fallaron " + fallos + " verificación(es).");
            System.exit(1);
        }
    }

    private static void reiniciar(CanalRemotoSimulado... canales) {
        for (CanalRemotoSimulado canal : canales) {
            canal.restablecer();
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    private static void verificar(String descripcion, boolean condicion) {
        System.out.println("   [Verificación] " + descripcion + ": " + (condicion ? "CORRECTO" : "FALLO"));
        if (!condicion) {
            fallos++;
        }
    }
}
