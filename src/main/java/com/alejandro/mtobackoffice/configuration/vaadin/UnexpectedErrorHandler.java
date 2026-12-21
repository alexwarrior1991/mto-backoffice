package com.alejandro.mtobackoffice.configuration.vaadin;

import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.Command;
import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ErrorHandler;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Lo que hace la aplicacion con un fallo que ninguna pantalla trato: lo apunta en el log y lo dice en la
 * pantalla de la persona, en vez de dejarla sin respuesta. Es el {@link ErrorHandler} de cada sesion de
 * Vaadin, el que recibe lo que lanza un boton o un dialogo y nadie recoge; el de Vaadin solo lo apuntaba.
 *
 * <p>Un fallo de la API que se escapo (una llamada sin su {@code try}) se dice como cualquier otro de la API
 * ({@link UiErrors#show(BackofficeApiException)}, con su referencia); lo demas, como «Error inesperado» con
 * lo que dice el fallo ({@link UiErrors#showUnexpected(Throwable)}). Como en mto-frontend, donde lo hace el
 * aviso de los fallos sin tratar del navegador.</p>
 */
@org.springframework.stereotype.Component
public class UnexpectedErrorHandler implements VaadinServiceInitListener, ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(UnexpectedErrorHandler.class);

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addSessionInitListener(init -> init.getSession().setErrorHandler(this));
    }

    @Override
    public void error(ErrorEvent event) {
        Throwable error = event.getThrowable();
        log.error("Fallo sin tratar en una pantalla", error);
        Optional<UI> ui = event.getComponent().flatMap(Component::getUI).or(() -> Optional.ofNullable(UI.getCurrent()));
        ui.ifPresent(current -> {
            Command show = () -> notify(error);
            // Lo normal: el fallo salio de una peticion de la persona, en el hilo de su pantalla y con su sesion
            // bloqueada. Desde otro hilo, se lleva a la pantalla con access().
            if (UI.getCurrent() == current || current.getSession() != null && current.getSession().hasLock()) {
                show.execute();
            } else {
                current.access(show);
            }
        });
    }

    private static void notify(Throwable error) {
        BackofficeApiException api = apiFailureIn(error);
        if (api != null) {
            UiErrors.show(api);
        } else {
            UiErrors.showUnexpected(error);
        }
    }

    /** El fallo de la API que hay en la cadena de causas, si hay uno. */
    static BackofficeApiException apiFailureIn(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause() == cause ? null : cause.getCause()) {
            if (cause instanceof BackofficeApiException api) {
                return api;
            }
        }
        return null;
    }
}
