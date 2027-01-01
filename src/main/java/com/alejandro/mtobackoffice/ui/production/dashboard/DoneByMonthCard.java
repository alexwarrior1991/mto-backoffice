package com.alejandro.mtobackoffice.ui.production.dashboard;

import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.ActivityProgress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.MonthlyWork;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartCard;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartLegend;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ColumnChart;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Hint;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Series.Slice;
import com.alejandro.mtobackoffice.ui.production.ProductionFormats;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Lo hecho cada mes de la actividad que se elija: cada una va en su unidad, asi que no se suman. */
class DoneByMonthCard extends ChartCard {

    private final Div chart = new Div();

    /** @param activities al menos una */
    DoneByMonthCard(List<ActivityProgress> activities) {
        super("Hecho cada mes", null, Width.WIDE);
        ComboBox<ActivityProgress> choice = new ComboBox<>();
        choice.setId("dashboard-activity");
        choice.setAriaLabel("Actividad");
        choice.setWidth("18em");
        choice.setItemLabelGenerator(ActivityProgress::name);
        choice.setItems(activities);
        choice.addValueChangeListener(change -> {
            if (change.getValue() == null) {
                choice.setValue(change.getOldValue());
            } else {
                show(change.getValue());
            }
        });
        withActions(choice).with(chart);
        choice.setValue(ActivityOrder.openingAt(activities));
    }

    private void show(ActivityProgress activity) {
        List<MonthlyWork> months = activity.months();
        boolean planned = months.stream().anyMatch(month -> month.planned() != null);
        setHint(activity.unit() == WorkUnit.METRE ? "En metros" : "En unidades");
        chart.removeAll();
        chart.add(new ChartLegend(planned ? List.of(DashboardSeries.PLANNED, DashboardSeries.DONE) : List.of(DashboardSeries.DONE)));
        chart.add(months.isEmpty() ? new Hint("El periodo no ha empezado") : new ColumnChart(activity.name() + " por mes", groups(months, planned)));
        if (activity.undated() != null && activity.undated().signum() > 0) {
            chart.add(new Hint(ProductionFormats.quantity(activity.undated(), activity.unit())
                    + " se marcaron a mano, sin decir que dia: cuentan en el avance y no salen aqui."));
        }
    }

    private static List<ColumnChart.Group> groups(List<MonthlyWork> months, boolean planned) {
        boolean manyYears = DashboardTexts.spanYears(months.stream().map(MonthlyWork::month).toList());
        return months.stream().map(month -> new ColumnChart.Group(DashboardTexts.month(month.month(), manyYears), slices(month, planned))).toList();
    }

    private static List<Slice> slices(MonthlyWork month, boolean planned) {
        Slice done = DashboardSeries.DONE.of(whole(month.done()));
        return planned ? List.of(DashboardSeries.PLANNED.of(whole(month.planned())), done) : List.of(done);
    }

    private static long whole(BigDecimal quantity) {
        return quantity == null ? 0 : quantity.setScale(0, RoundingMode.HALF_UP).longValueExact();
    }
}
