package com.alejandro.mtobackoffice.ui.dashboard.chart;

import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.chart.CurveChart.Point;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * La curva del avance pasada a su dibujo, con las mismas cuentas que {@code curveLayout} de mto-frontend: cada dia en su sitio,
 * no uno por punto, porque no estan a la misma distancia.
 */
final class CurveLayout {

    /** El dibujo, en sus unidades: la tarjeta lo estira. */
    static final int WIDTH = 620;
    static final int HEIGHT = 214;
    static final int LEFT = 38;
    static final int RIGHT = 12;
    static final int TOP = 12;
    private static final int BOTTOM = 24;

    /** Los meses que caben escritos debajo sin pisarse, y los dias que tiene que tener uno para que quepa su nombre. */
    private static final int MAX_MONTHS = 17;
    private static final int MIN_MONTH_DAYS = 10;
    /** Lo que ocupa una cifra al lado de su punto: mas cerca del borde, va al otro lado. */
    private static final int LABEL_ROOM = 92;

    /** El nombre de un mes, en el centro de sus dias. */
    record MonthMark(String label, double x) {
    }

    /** El dia hasta el que hay real, con las cifras de lo real y de lo previsto; nula la que no haya. */
    record Today(double x, Figure actual, Figure planned) {
    }

    /** Una cifra escrita: donde esta su punto, y donde y hacia donde se escribe. */
    record Figure(BigDecimal ratio, double y, double labelX, double labelY, String anchor) {
    }

    /** Lo que se toca de la curva al pasar por encima de un punto. */
    record Strip(Point point, double x, double width) {
    }

    private final List<Point> points;
    private final LocalDate first;
    private final LocalDate last;
    private final LocalDate asOf;

    CurveLayout(List<Point> points, LocalDate asOf) {
        this.points = points;
        this.first = points.getFirst().day();
        this.last = points.getLast().day();
        this.asOf = asOf;
    }

    double x(LocalDate day) {
        double days = Math.max(1, ChronoUnit.DAYS.between(first, last));
        return round(LEFT + ChronoUnit.DAYS.between(first, day) / days * (WIDTH - LEFT - RIGHT));
    }

    double y(double ratio) {
        return round(TOP + (1 - ChartMath.within(ratio)) * (HEIGHT - TOP - BOTTOM));
    }

    double base() {
        return y(0);
    }

    /** El trazo de lo que haya; vacio si nada. */
    String path(Function<Point, BigDecimal> value) {
        List<Point> known = points.stream().filter(point -> value.apply(point) != null).toList();
        return known.stream().map(point -> (point == known.getFirst() ? "M" : "L") + number(x(point.day())) + " " + number(y(value.apply(point).doubleValue())))
                .collect(Collectors.joining(" "));
    }

    /** Lo de debajo de lo real, hasta el suelo; vacio si no llega a dos puntos. */
    String area() {
        List<Point> reached = points.stream().filter(point -> point.actual() != null).toList();
        return reached.size() < 2 ? "" : "%s L%s %s L%s %s Z".formatted(path(Point::actual), number(x(reached.getLast().day())), number(base()),
                number(x(reached.getFirst().day())), number(base()));
    }

    /** La cifra de arriba va hacia dentro y por encima de su punto; la de abajo, por debajo. Asi no pisan las curvas. */
    Optional<Today> today() {
        return points.stream().filter(point -> point.day().equals(asOf)).findFirst().map(point -> {
            double x = x(point.day());
            boolean plannedAbove = point.actual() == null || point.planned() != null && point.planned().compareTo(point.actual()) > 0;
            return new Today(x, figure(point.actual(), x, !plannedAbove), figure(point.planned(), x, plannedAbove));
        });
    }

    private Figure figure(BigDecimal ratio, double x, boolean above) {
        if (ratio == null) {
            return null;
        }
        double y = y(ratio.doubleValue());
        return above ? upper(ratio, x, y) : lower(ratio, x, y);
    }

    private static Figure upper(BigDecimal ratio, double x, double y) {
        boolean atTheStart = x < LABEL_ROOM;
        return new Figure(ratio, y, atTheStart ? x + 9 : x - 9, Math.max(TOP + 8, y - 7), atTheStart ? "start" : "end");
    }

    /** Cerca del borde va a la izquierda, debajo de la curva y no encima. */
    private Figure lower(BigDecimal ratio, double x, double y) {
        boolean atTheEnd = x > WIDTH - LABEL_ROOM;
        return new Figure(ratio, y, atTheEnd ? x - 9 : x + 9, Math.min(base() - 4, y + (atTheEnd ? 20 : 13)), atTheEnd ? "end" : "start");
    }

    /** Los meses del periodo, con su ano en el primero y en cada enero; si son muchos, uno de cada varios. */
    List<MonthMark> months() {
        List<YearMonth> all = Stream.iterate(YearMonth.from(first), month -> !month.isAfter(YearMonth.from(last)), month -> month.plusMonths(1)).toList();
        List<YearMonth> readable = all.size() == 1 ? all : all.stream().filter(month -> ChronoUnit.DAYS.between(start(month), end(month)) + 1 >= MIN_MONTH_DAYS).toList();
        int every = Math.ceilDiv(readable.size(), MAX_MONTHS);
        List<MonthMark> marks = new ArrayList<>();
        for (int index = 0; index < readable.size(); index += every) {
            YearMonth month = readable.get(index);
            boolean withYear = index == 0 || month.getMonthValue() == 1 || every > 1;
            LocalDate middle = start(month).plusDays(ChronoUnit.DAYS.between(start(month), end(month)) / 2);
            marks.add(new MonthMark(DashboardTexts.month(month, withYear), x(middle)));
        }
        return marks;
    }

    private LocalDate start(YearMonth month) {
        return month.atDay(1).isBefore(first) ? first : month.atDay(1);
    }

    private LocalDate end(YearMonth month) {
        return month.atEndOfMonth().isAfter(last) ? last : month.atEndOfMonth();
    }

    /** Una franja por punto, hasta la mitad del camino a sus vecinos. */
    List<Strip> strips() {
        List<Strip> strips = new ArrayList<>();
        for (int index = 0; index < points.size(); index++) {
            double x = x(points.get(index).day());
            double from = index == 0 ? LEFT : (x(points.get(index - 1).day()) + x) / 2;
            double to = index == points.size() - 1 ? WIDTH - RIGHT : (x + x(points.get(index + 1).day())) / 2;
            strips.add(new Strip(points.get(index), round(from), round(to - from)));
        }
        return strips;
    }

    private static double round(double value) {
        return Math.round(value * 10) / 10.0;
    }

    /** Una cifra del dibujo, sin decimales de mas: «190», «230.1». */
    static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.format(Locale.ROOT, "%.1f", value);
    }
}
