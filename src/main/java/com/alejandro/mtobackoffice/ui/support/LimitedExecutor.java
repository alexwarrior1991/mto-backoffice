package com.alejandro.mtobackoffice.ui.support;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Un turno para como mucho {@code max} tareas a la vez sobre otro executor: las demas esperan en su orden. Es el
 * {@code limitConcurrency} de mto-frontend. Lo usa el mapa cartografico para pedir los mapas de produccion de sus
 * vias de cuatro en cuatro, en hilos de fondo (el executor de tareas de Spring: virtuales, si estan activos), sin
 * ocupar el hilo de la pantalla.
 *
 * <p>Una tarea que falla no para a las que esperan: su fallo sale por su hilo, y el turno pasa a la siguiente.</p>
 *
 * <p>Una tarea que el otro executor rechaza (la aplicacion se cierra) no se pierde en silencio: su turno se
 * devuelve y ella vuelve a la cabeza de la cola. Si el rechazo ocurre en el hilo de quien llama a
 * {@link #execute}, su tarea sale de la cola y el rechazo le llega a el; si ocurre al pasar el turno desde una
 * tarea que termina, se deja de repartir y lo que espera sigue en la cola, para cuando quede libre otro turno o
 * llegue otro {@code execute}.</p>
 */
public final class LimitedExecutor implements Executor {

    private final Executor delegate;
    private final int max;
    private final Deque<Runnable> waiting = new ArrayDeque<>();
    private int running;

    public LimitedExecutor(Executor delegate, int max) {
        if (max < 1) {
            throw new IllegalArgumentException("Hace falta al menos un turno");
        }
        this.delegate = Objects.requireNonNull(delegate);
        this.max = max;
    }

    @Override
    public void execute(Runnable task) {
        Objects.requireNonNull(task);
        synchronized (waiting) {
            waiting.add(task);
        }
        RejectedExecutionException rejected = drain();
        if (rejected != null) {
            boolean withdrawn;
            synchronized (waiting) {
                withdrawn = waiting.removeLastOccurrence(task);
            }
            // Si ya no esta en la cola, otro hilo le dio turno entre medias: corre, y no hay nada que rechazar.
            if (withdrawn) {
                throw rejected;
            }
        }
    }

    /** Reparte los turnos libres entre lo que espera, en su orden; devuelve el rechazo que lo paro, si lo hubo. */
    private RejectedExecutionException drain() {
        while (true) {
            Runnable task;
            synchronized (waiting) {
                if (running >= max || waiting.isEmpty()) {
                    return null;
                }
                running++;
                task = waiting.poll();
            }
            AtomicBoolean started = new AtomicBoolean();
            try {
                delegate.execute(() -> {
                    started.set(true);
                    try {
                        task.run();
                    } finally {
                        done();
                    }
                });
            } catch (RejectedExecutionException rejected) {
                if (started.get()) {
                    // Un executor que corre en el hilo de quien llama: es el fallo de la tarea, y su turno ya se devolvio.
                    throw rejected;
                }
                synchronized (waiting) {
                    running--;
                    waiting.addFirst(task);
                }
                return rejected;
            }
        }
    }

    private void done() {
        synchronized (waiting) {
            running--;
        }
        // Un rechazo al pasar el turno no es el fallo de la tarea que termina: lo que espera sigue en la cola.
        drain();
    }
}
