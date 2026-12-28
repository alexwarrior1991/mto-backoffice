package com.alejandro.mtobackoffice.ui.stock;

import com.alejandro.mtobackoffice.client.dto.stock.ProjectSummaryDto;
import com.alejandro.mtobackoffice.client.dto.stock.StockLabels;
import com.alejandro.mtobackoffice.ui.support.Formats;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Como se pintan cantidades y fechas del almacen: lo comun a todos los modulos, en {@link Formats}. */
public final class StockFormats {

    /**
     * El ancho de partida de una columna que nombra un proyecto o un proveedor con su codigo y su nombre:
     * crece con el sitio que sobre, no con el texto, que se corta con puntos suspensivos.
     */
    public static final String REFERENCE_WIDTH = "14rem";

    /** El ancho de partida de la columna del material (codigo y nombre) junto a esas: que al menos se lea su codigo entero. */
    public static final String MATERIAL_WIDTH = "12rem";

    private StockFormats() {
    }

    /** Una referencia del almacen como la nombra {@link StockLabels}: «EP-8 - EP6»; sin nombre, el codigo; sin nada, vacio. */
    public static String reference(String code, String name) {
        return StockLabels.codeAndName(code, name);
    }

    /** El proyecto de una reserva o de un movimiento; sin proyecto, nada. */
    public static String reference(ProjectSummaryDto project) {
        return project == null ? "" : project.label();
    }

    /** Sin ceros de relleno: el servicio guarda seis decimales y devuelve {@code 10.000000}. */
    public static String quantity(BigDecimal value) {
        return Formats.quantity(value);
    }

    public static String dateTime(Instant instant) {
        return Formats.dateTime(instant);
    }

    public static Instant toInstant(LocalDateTime dateTime) {
        return Formats.toInstant(dateTime);
    }

    /** El principio del dia, para un {@code dateFrom}. */
    public static Instant startOfDay(LocalDate date) {
        return Formats.startOfDay(date);
    }

    /** El ultimo instante del dia, para un {@code dateTo} inclusivo. */
    public static Instant endOfDay(LocalDate date) {
        return Formats.endOfDay(date);
    }
}
