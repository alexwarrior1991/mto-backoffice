package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.MarkingRequest;
import com.alejandro.mtobackoffice.client.dto.production.MarkingResultDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Lo que comparten los apartados de «Marcar avance»: el paquete y las vias elegidas (ninguna, todas las del paquete), los
 * nombres, la nota, y marcar y desmarcar, con lo que se dice despues.
 *
 * @param offered las vias del paquete con algo que construir
 * @param changed se llama con el apartado que ha cambiado algo, para que los demas relean al abrirse
 */
record MarkingScope(ProductionClients clients, ProductionNames names, Long packageId, List<Long> trackIds, List<Long> offered, Supplier<String> notes,
                    Consumer<Object> changed) {

    /** Las vias que se marcan una a una: las elegidas o, sin ninguna, las del paquete. */
    List<Long> tracks() {
        return trackIds.isEmpty() ? offered : trackIds;
    }

    boolean mark(Object source, MarkingRequest request, boolean quiet) {
        return run(source, () -> Marks.marked(clients.markings().mark(request)), quiet);
    }

    boolean clear(Object source, MarkingRequest request, boolean quiet) {
        return run(source, () -> Marks.cleared(clients.markings().clear(request)), quiet);
    }

    /** Si ha cambiado algo. {@code quiet}: solo se dice lo que no ha cambiado, porque lo demas se ve en la propia casilla. */
    private boolean run(Object source, Supplier<Marks.Outcome> action, boolean quiet) {
        try {
            Marks.Outcome outcome = action.get();
            if (!outcome.done()) {
                Notification.show(outcome.message(), 10000, Notification.Position.BOTTOM_START).addThemeVariants(NotificationVariant.LUMO_WARNING);
            } else if (!quiet) {
                Screens.success(outcome.message());
            }
            return outcome.done();
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            return false;
        } finally {
            // Tambien si falla: de una respuesta que no llego no se sabe si el servicio lo hizo.
            changed.accept(source);
        }
    }
}
