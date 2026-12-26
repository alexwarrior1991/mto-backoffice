package com.alejandro.mtobackoffice.ui.support;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.Executor;

/**
 * Un turno para como mucho {@code max} tareas a la vez sobre otro executor: las demas esperan en su orden. Es el
 * {@code limitConcurrency} de mto-frontend. Lo usa el mapa cartografico para pedir los mapas de produccion de sus
 * vias de cuatro en cuatro, en hilos de fondo (el executor de tareas de Spring: virtuales, si estan activos), sin
 * ocupar el hilo de la pantalla.
 *
 * <p>Una tarea que falla no para a las que esperan: su fallo sale por su hilo, y el turno pasa a la siguiente.</p>
 */
public final class LimitedExecutor implements Executor {

    private final Executor delegate;
    private final int max;
    private final Queue<Runnable> waiting = new ArrayDeque<>();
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
        next();
    }

    private void next() {
        Runnable task;
        synchronized (waiting) {
            if (running >= max || waiting.isEmpty()) {
                return;
            }
            running++;
            task = waiting.poll();
        }
        try {
            delegate.execute(() -> {
                try {
                    task.run();
                } finally {
                    done();
                }
            });
        } catch (RuntimeException rejected) {
            // El executor ya no admite tareas (la aplicacion se cierra): el turno se devuelve.
            done();
            throw rejected;
        }
    }

    private void done() {
        synchronized (waiting) {
            running--;
        }
        next();
    }
}
