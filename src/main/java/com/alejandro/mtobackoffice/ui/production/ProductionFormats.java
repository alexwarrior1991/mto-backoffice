package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.ActivityDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.ReportStatus;
import com.alejandro.mtobackoffice.client.dto.production.WireRunDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.vaadin.flow.component.html.Span;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

/** Como se dicen las cifras y los estados de produccion. Aqui no se calcula nada: solo se pinta lo que da el servicio. */
public final class ProductionFormats {

    private ProductionFormats() {
    }

    /** Una cifra sin ceros de mas: {@code 1200.500} es «1200.5». */
    public static String number(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    /** «12 ud», «640.5 m». */
    public static String quantity(BigDecimal quantity, WorkUnit unit) {
        if (quantity == null) {
            return "";
        }
        return unit == null ? number(quantity) : number(quantity) + " " + unit.label();
    }

    /** «1 de 2 ud». */
    public static String doneOfTotal(BigDecimal done, BigDecimal total, WorkUnit unit) {
        return number(done == null ? BigDecimal.ZERO : done) + " de " + quantity(total == null ? BigDecimal.ZERO : total, unit);
    }

    /** Una fraccion del servicio ({@code 0.4500}) como porcentaje: «45 %». */
    public static String percent(BigDecimal ratio) {
        return ratio == null ? "" : ratio.movePointRight(2).stripTrailingZeros().toPlainString() + " %";
    }

    /** La fraccion acotada entre 0 y 1, para una barra. */
    public static double fraction(BigDecimal ratio) {
        return ratio == null ? 0 : Math.max(0, Math.min(1, ratio.doubleValue()));
    }

    public static String date(LocalDate date) {
        return date == null ? "" : Formats.date(date);
    }

    /** Las partes que hay, separadas por {@code ·}; lo vacio no deja separadores sueltos. */
    public static String join(String... parts) {
        return Arrays.stream(parts).filter(Objects::nonNull).filter(part -> !part.isBlank()).collect(Collectors.joining(" · "));
    }

    /** «PR-000042 · 03/12/2026 · Noche»: como se nombra un parte en un titulo y en una confirmacion. */
    public static String reportLabel(DailyReportDto report) {
        return join(report.code(), date(report.reportDate()), report.shift() == null ? null : report.shift().label());
    }

    /** La insignia del estado de un parte: gris en borrador, azul enviado, verde aprobado. */
    public static Span statusBadge(ReportStatus status) {
        Span badge = new Span(status == null ? "" : status.label());
        badge.getElement().getThemeList().add("badge");
        if (status == ReportStatus.APPROVED) {
            badge.getElement().getThemeList().add("success");
        } else if (status != ReportStatus.SUBMITTED) {
            badge.getElement().getThemeList().add("contrast");
        }
        return badge;
    }

    /** Como quedo un parte en una revision de su historial. */
    public static String describe(DailyReportDto report) {
        return join(report.code(), date(report.reportDate()), report.shift() == null ? null : report.shift().label(),
                report.status() == null ? null : report.status().label(),
                report.rejectionReason() == null ? null : "Rechazado: " + report.rejectionReason());
    }

    public static String describe(WireRunDto run) {
        return join(run.code(), "kp " + number(run.startKp()) + " a " + number(run.endKp()), quantity(run.lengthM(), WorkUnit.METRE),
                run.isEnabled() ? null : "Desactivado");
    }

    public static String describe(ActivityDto activity) {
        return join(activity.name(), "orden " + activity.sortOrder(), "peso " + number(activity.weight()), activity.isActive() ? null : "Inactiva");
    }
}
