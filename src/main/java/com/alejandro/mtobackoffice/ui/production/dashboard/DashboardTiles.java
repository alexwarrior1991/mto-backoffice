package com.alejandro.mtobackoffice.ui.production.dashboard;

import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.Pace;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.Progress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.ReportFigures;
import com.alejandro.mtobackoffice.client.dto.production.ProgressStatus;
import com.alejandro.mtobackoffice.client.dto.production.ReportStatus;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.chart.StatTile;
import com.alejandro.mtobackoffice.ui.production.TargetsView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.RouterLink;

/** Las seis cifras del panel de la obra. */
class DashboardTiles extends Div {

    DashboardTiles(ProductionDashboardDto dashboard, ReportLinks reports) {
        addClassName("mto-ov-tiles");
        add(progress(dashboard.progress()), againstThePlan(dashboard.progress()), pace(dashboard.pace()),
                new StatTile("Fin previsto", DashboardTexts.monthOf(dashboard.plannedEnd()), new Text(endAtThisPace(dashboard))),
                toApprove(dashboard.reports(), reports),
                new StatTile("Horas trabajadas", DashboardTexts.grouped(dashboard.reports().personHours()),
                        new Text(DashboardTexts.count(dashboard.teams().size(), "equipo", "equipos"))).withUnit("h"));
    }

    private static StatTile progress(Progress progress) {
        String planned = progress.isPlanned() ? "Previsto: " + DashboardTexts.percent(progress.plannedRatio()) : "Sin nada previsto";
        return new StatTile("Avance", DashboardTexts.percent(progress.ratio()), new Text(planned)).withMeter(progress.ratio());
    }

    private static StatTile againstThePlan(Progress progress) {
        String title = "Frente a lo previsto";
        if (progress.gap() == null) {
            return new StatTile(title, DashboardTexts.NONE, new RouterLink("Poner fechas en Planificacion", TargetsView.class));
        }
        return new StatTile(title, DashboardTexts.points(progress.gap(), 0), new Text(progress.status() == null ? "" : progress.status().label()))
                .withUnit("puntos").alertingIf(progress.status() == ProgressStatus.BEHIND);
    }

    private static StatTile pace(Pace pace) {
        if (pace == null) {
            return new StatTile("Ritmo", DashboardTexts.NONE, new Text("Sin partes todavia"));
        }
        return new StatTile("Ritmo", DashboardTexts.points(pace.ratioPerMonth(), 1), new Text("al mes, ultimos " + DashboardTexts.count(pace.days(), "dia", "dias")))
                .withUnit("puntos");
    }

    /** Cuando acabaria a este ritmo: una regla de tres del servicio, que no siempre tiene respuesta. */
    private static String endAtThisPace(ProductionDashboardDto dashboard) {
        if (dashboard.progress().isFinished()) {
            return "Terminada";
        }
        Pace pace = dashboard.pace();
        return pace == null || pace.expectedEnd() == null ? "A este ritmo, sin fecha" : "A este ritmo, " + DashboardTexts.monthOf(pace.expectedEnd());
    }

    private static StatTile toApprove(ReportFigures figures, ReportLinks reports) {
        String total = "de " + DashboardTexts.grouped(figures.total());
        Component[] note = figures.submitted() == 0 || !reports.available() ? new Component[]{new Text(total)}
                : new Component[]{new Text(total + " · "), reports.to("Verlos", ReportStatus.SUBMITTED)};
        return new StatTile("Partes por aprobar", String.valueOf(figures.submitted()), note);
    }
}
