package com.alejandro.mtobackoffice.ui.dashboard;

import com.alejandro.mtobackoffice.ui.dashboard.DashboardPeriod.Kind;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.select.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

/** El periodo: uno de los que ofrece la pantalla, o dos dias a medida, que parten de los del que habia. */
public class PeriodPicker extends Div {

    private final Select<Kind> kind = new Select<>();
    private final DatePicker from = new DatePicker("Desde");
    private final DatePicker to = new DatePicker("Hasta");
    private DashboardPeriod value;
    /** Los dias que se ven con «Toda la obra», que no los dice: son los de la respuesta. */
    private DashboardPeriod shown;
    /** Mientras se pone el que llega en la URL, no se avisa a nadie. */
    private boolean applying;

    public PeriodPicker(String idPrefix, PeriodOptions options, Consumer<DashboardPeriod> onChange) {
        value = options.initial();
        shown = DashboardPeriod.of(Kind.THIS_YEAR);
        addClassName("mto-ov-controls");
        kind.setLabel("Periodo");
        kind.setId(idPrefix + "-period");
        kind.setItems(options.kinds());
        kind.setItemLabelGenerator(Kind::label);
        kind.setWidth("12em");
        kind.addValueChangeListener(change -> {
            if (!applying) {
                onChange.accept(change.getValue() == Kind.CUSTOM ? custom() : DashboardPeriod.of(change.getValue()));
            }
        });
        from.setId(idPrefix + "-from");
        to.setId(idPrefix + "-to");
        for (DatePicker day : List.of(from, to)) {
            day.setWidth("10em");
            day.addValueChangeListener(change -> {
                if (!applying) {
                    onChange.accept(DashboardPeriod.between(from.getValue(), to.getValue()));
                }
            });
        }
        add(kind, from, to);
    }

    private DashboardPeriod custom() {
        return (value.kind() == Kind.WHOLE ? shown : value).on(Formats.today());
    }

    /** Los dias que dice la respuesta: de ellos parte «A medida» desde «Toda la obra». */
    public void showing(LocalDate first, LocalDate last) {
        shown = DashboardPeriod.between(first, last);
    }

    /** Ensena uno sin avisar a nadie. */
    public void show(DashboardPeriod period) {
        value = period;
        applying = true;
        try {
            boolean custom = period.kind() == Kind.CUSTOM;
            kind.setValue(period.kind());
            from.setValue(period.from());
            to.setValue(period.to());
            from.setMax(period.to());
            to.setMin(period.from());
            from.setVisible(custom);
            to.setVisible(custom);
        } finally {
            applying = false;
        }
    }
}
