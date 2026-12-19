package com.alejandro.mtobackoffice.client.dto.jobs;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Lo que contiene un formato de exportacion de perfiles, tal como lo cuenta mto-configuration con la
 * misma lista con la que escribe la cabecera del CSV ({@code GET /profiles/jobs/export/formats}). La
 * pantalla no copia ninguna columna: ensena lo que llega.
 *
 * <p>{@code name} es el {@code mapperType} que viaja al exportar. Lo que falte se lee como vacio
 * ({@link #titleOrName()}, {@link #columnsOrEmpty()}, {@link #notesOrEmpty()}). {@code defaultFormat} y
 * {@code headerRow} son {@code Boolean} para que uno que no lo diga se lea igual, y no tumbe la lista
 * entera: sin {@code defaultFormat}, no es el de por defecto ({@link #byDefault()}); sin
 * {@code headerRow}, con cabecera, que es lo que escribe el servicio.</p>
 */
public record ExportFormatDto(String name, String title, String summary, Boolean defaultFormat,
                              List<Column> columns, String fileType, String separator, String encoding,
                              Boolean headerRow, String missingValue, String rowOrder, String sample,
                              List<String> notes) {

    /** Una columna del fichero, en su orden: su nombre en la cabecera, que es y un ejemplo. */
    public record Column(String name, String description, String example) {
    }

    public boolean byDefault() {
        return Boolean.TRUE.equals(defaultFormat);
    }

    public String titleOrName() {
        return title == null || title.isBlank() ? name : title;
    }

    public List<Column> columnsOrEmpty() {
        return columns == null ? List.of()
                : columns.stream().filter(Objects::nonNull).filter(column -> column.name() != null && !column.name().isBlank()).toList();
    }

    public List<String> notesOrEmpty() {
        return notes == null ? List.of() : notes.stream().filter(note -> note != null && !note.isBlank()).toList();
    }

    public boolean hasHeaderRow() {
        return headerRow == null || headerRow;
    }

    /** Como es el fichero, en etiquetas: el tipo, el separador, la codificacion, la cabecera y lo que falta. */
    public List<String> facts() {
        return Stream.of(
                        blankToNull(fileType),
                        separator == null || separator.isEmpty() ? null : "Separador «" + separator + "»",
                        blankToNull(encoding),
                        hasHeaderRow() ? "Con cabecera" : "Sin cabecera",
                        missingValue == null || missingValue.isBlank() ? null : "Vacio: " + missingValue)
                .filter(Objects::nonNull)
                .toList();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
