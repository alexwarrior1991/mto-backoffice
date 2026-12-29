package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.ui.maintenance.overview.OverviewPeriod.Kind;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.select.Select;

import java.util.List;
import java.util.function.Consumer;

/** El periodo: uno de los de siempre, o dos dias a medida, que parten de los del que habia. */
class PeriodPicker extends Div {

    private final Select<Kind> kind = new Select<>();
    private final DatePicker from = new DatePicker("Desde");
    private final DatePicker to = new DatePicker("Hasta");
    private OverviewPeriod value = OverviewPeriod.THIS_YEAR;
    /** Mientras se pone el que llega en la URL, no se avisa a nadie. */
    private boolean applying;

    PeriodPicker(String idPrefix, Consumer<OverviewPeriod> onChange) {
        addClassName("mto-ov-controls");
        kind.setLabel("Periodo");
        kind.setId(idPrefix + "-period");
        kind.setItems(Kind.values());
        kind.setItemLabelGenerator(Kind::label);
        kind.setWidth("12em");
        kind.addValueChangeListener(change -> {
            if (!applying) {
                onChange.accept(change.getValue() == Kind.CUSTOM ? value.on(Formats.today()) : OverviewPeriod.of(change.getValue()));
            }
        });
        from.setId(idPrefix + "-from");
        to.setId(idPrefix + "-to");
        for (DatePicker day : List.of(from, to)) {
            day.setWidth("10em");
            day.addValueChangeListener(change -> {
                if (!applying) {
                    onChange.accept(OverviewPeriod.between(from.getValue(), to.getValue()));
                }
            });
        }
        add(kind, from, to);
    }

    /** Ensena uno sin avisar a nadie. */
    void show(OverviewPeriod period) {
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
