package com.alejandro.mtobackoffice.ui.maintenance.overview.chart;

import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.Series.Slice;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.LongStream;

/**
 * Las cuentas de las graficas: ninguna suma lo que ya suma el servicio, solo la pasan a tamanos. Las mismas de
 * {@code overviewCharts.js} de mto-frontend.
 */
public final class ChartMath {

    /** El hueco entre dos trozos de un anillo, en grados, y lo menos que ocupa uno. */
    private static final double DONUT_GAP = 2;
    private static final double SMALLEST_ARC = 0.5;
    private static final int AXIS_LINES = 4;

    private ChartMath() {
    }

    /** Un trozo de anillo: donde empieza y cuanto ocupa, en grados. */
    public record Arc(Slice slice, double start, double sweep) {
    }

    /** El tope de un eje de recuentos y sus lineas, de cero a el. */
    public record Axis(long top, List<Long> ticks) {
    }

    static long total(List<Slice> slices) {
        return slices.stream().mapToLong(Slice::value).sum();
    }

    /** Los trozos de un anillo: lo que vale cero no ocupa nada, y uno solo da la vuelta entera. */
    public static List<Arc> arcs(List<Slice> slices) {
        long total = total(slices);
        if (total == 0) {
            return List.of();
        }
        List<Slice> present = slices.stream().filter(slice -> slice.value() > 0).toList();
        double gap = present.size() > 1 ? DONUT_GAP : 0;
        List<Arc> arcs = new ArrayList<>();
        double start = 0;
        for (Slice slice : present) {
            double sweep = 360.0 * slice.value() / total;
            arcs.add(new Arc(slice, start + gap / 2, Math.max(SMALLEST_ARC, sweep - gap)));
            start += sweep;
        }
        return List.copyOf(arcs);
    }

    /** Un eje que llega al primer numero redondo donde cabe todo. */
    public static Axis axis(LongStream values) {
        long max = Math.max(1, values.max().orElse(0));
        double rough = (double) max / AXIS_LINES;
        double magnitude = Math.pow(10, Math.floor(Math.log10(rough)));
        double step = LongStream.of(1, 2, 5, 10).mapToDouble(factor -> factor * magnitude).filter(candidate -> candidate >= rough).findFirst().orElse(rough);
        long whole = Math.max(1, Math.round(step));
        long top = Math.ceilDiv(max, whole) * whole;
        return new Axis(top, LongStream.rangeClosed(0, top / whole).mapToObj(line -> line * whole).toList());
    }

    /** Una parte de algo como porcentaje de CSS, «12.5%». */
    static String percent(double part, double whole) {
        return whole == 0 ? "0%" : String.format(Locale.ROOT, "%.2f%%", 100 * part / whole);
    }

    /** Una parte de algo como se lee, «13 %». */
    static String share(long part, long whole) {
        return whole == 0 ? "—" : Math.round(100.0 * part / whole) + " %";
    }
}
