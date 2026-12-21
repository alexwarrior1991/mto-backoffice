package com.alejandro.mtobackoffice.ui.support;

import com.vaadin.flow.component.datetimepicker.DateTimePicker;

/**
 * Un campo de fecha y hora: el dia, con su calendario, y la hora, con su desplegable, como en mto-frontend.
 * Con las dos partes vacias no dice nada ({@code Vacio: ahora} donde se ofrece); con una sola, el Binder
 * no lo acepta (el validador del propio campo) y lo dice en el campo, en vez de dejarlo en rojo sin texto:
 * antes un dia elegido sin hora no se guardaba y no se sabia por que.
 */
public final class DateTimeFields {

    /** Solo el dia o solo la hora. */
    public static final String INCOMPLETE = "Falta el dia o la hora";

    /** Lo escrito no es una fecha o una hora. */
    public static final String UNREADABLE = "Fecha u hora no validas";

    private DateTimeFields() {
    }

    public static DateTimePicker picker(String label) {
        DateTimePicker picker = new DateTimePicker(label);
        picker.setI18n(new DateTimePicker.DateTimePickerI18n()
                .setIncompleteInputErrorMessage(INCOMPLETE)
                .setBadInputErrorMessage(UNREADABLE));
        return picker;
    }
}
