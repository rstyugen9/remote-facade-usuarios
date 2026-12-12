package com.ejemplo.fachada.simulacion;

import com.ejemplo.fachada.excepciones.ErrorComunicacionException;
import com.ejemplo.fachada.excepciones.TiempoAgotadoException;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Componente de prueba que representa la red entre la fachada y un servicio interno.
 * Permite simular latencia, fallos de comunicación y tiempo máximo de espera,
 * sin red real, credenciales ni dependencias externas.
 */
public class CanalRemotoSimulado {

    private static final ExecutorService EJECUTOR = Executors.newCachedThreadPool(tarea -> {
        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        return hilo;
    });

    private final String nombreServicio;
    private final long latenciaBaseMs;
    private final long tiempoMaximoMs;
    private volatile long latenciaMs;
    private final AtomicInteger fallosPendientes = new AtomicInteger();
    private final AtomicInteger llamadasRealizadas = new AtomicInteger();

    public CanalRemotoSimulado(String nombreServicio, long latenciaBaseMs, long tiempoMaximoMs) {
        this.nombreServicio = nombreServicio;
        this.latenciaBaseMs = latenciaBaseMs;
        this.latenciaMs = latenciaBaseMs;
        this.tiempoMaximoMs = tiempoMaximoMs;
    }

    /** Ejecuta la llamada "remota" aplicando latencia, fallos programados y tiempo máximo. */
    public <T> T invocar(Callable<T> llamada) throws ErrorComunicacionException {
        llamadasRealizadas.incrementAndGet();
        Future<T> futuro = EJECUTOR.submit(() -> {
            Thread.sleep(latenciaMs);
            if (fallosPendientes.get() > 0) {
                fallosPendientes.decrementAndGet();
                throw new ErrorComunicacionException(
                        "Conexión interrumpida con el servicio de " + nombreServicio);
            }
            return llamada.call();
        });
        try {
            return futuro.get(tiempoMaximoMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            futuro.cancel(true);
            throw new TiempoAgotadoException("El servicio de " + nombreServicio
                    + " no respondió en " + tiempoMaximoMs + " ms");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ErrorComunicacionException("Llamada interrumpida a " + nombreServicio, e);
        } catch (ExecutionException e) {
            Throwable causa = e.getCause();
            if (causa instanceof ErrorComunicacionException errorComunicacion) {
                throw errorComunicacion;
            }
            if (causa instanceof RuntimeException errorNegocio) {
                throw errorNegocio; // errores de negocio: llegan intactos a la fachada
            }
            throw new ErrorComunicacionException("Error inesperado en " + nombreServicio, causa);
        }
    }

    // ---- control de la simulación (solo para pruebas) ----
    public void programarFallos(int cantidad) { fallosPendientes.set(cantidad); }

    public void establecerLatenciaMs(long milisegundos) { this.latenciaMs = milisegundos; }

    public void restablecer() {
        fallosPendientes.set(0);
        latenciaMs = latenciaBaseMs;
        llamadasRealizadas.set(0);
    }

    public int getLlamadasRealizadas() { return llamadasRealizadas.get(); }
}
