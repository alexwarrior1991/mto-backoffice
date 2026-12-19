package com.alejandro.mtobackoffice.ui.jobs;

import com.alejandro.mtobackoffice.client.dto.jobs.ExportFormatDto;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeTable;
import com.vaadin.flow.component.html.NativeTableRow;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.popover.PopoverPosition;
import com.vaadin.flow.component.popover.PopoverVariant;

import java.util.List;

/**
 * Lo que contiene un formato de exportacion, en un {@link Popover} que se abre al pasar el raton por su
 * boton, al llegar a el con el teclado y al tocarlo (el port de {@code ExportFormatPopover} de
 * mto-frontend, con el mismo comportamiento):
 *
 * <ul>
 *   <li>Con el raton se abre al entrar y se cierra al salir, con un momento para pasar del boton al
 *   recuadro; con el teclado, al enfocar el boton y al salir de el. Son los disparadores de Vaadin.</li>
 *   <li>Pulsar el boton lo deja fijo hasta pulsarlo otra vez, pulsar fuera o Escape. El clic no es un
 *   disparador de Vaadin a proposito: cierra lo que el raton acaba de abrir, y al tocar en un movil (que
 *   emula el raton antes del clic) se abriria y se cerraria a la vez. Lo lleva el servidor
 *   ({@link #pinned}).</li>
 * </ul>
 *
 * <p>Va por encima de la pantalla, debajo del boton (o encima si no cabe), nunca mas ancho que ella, y su
 * cuerpo se desplaza si no cabe. Su tabla deja el ejemplo de cada columna en su propia columna si hay
 * sitio, y debajo del nombre si no (una consulta de contenedor en {@code styles.css}). Todo es texto: lo
 * que llega del servicio nunca se interpreta como HTML.</p>
 */
final class ExportFormatPopover {

    /** Lo que espera a cerrarse al salir el raton: el tiempo de llegar del boton al recuadro. */
    static final int HIDE_DELAY_MS = 180;

    private final Button trigger = new Button();
    private final Popover popover = new Popover();
    private boolean pinned;

    ExportFormatPopover() {
        trigger.setId("export-format-info");
        trigger.setIcon(VaadinIcon.INFO_CIRCLE_O.create());
        trigger.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        trigger.addClassName("mto-format-trigger");
        trigger.addClickListener(click -> {
            if (pinned && popover.isOpened()) {
                popover.close();
            } else {
                pinned = true;
                popover.open();
            }
        });

        popover.setTarget(trigger);
        popover.setOpenOnHover(true);
        popover.setOpenOnFocus(true);
        popover.setOpenOnClick(false);
        popover.setHoverDelay(0);
        popover.setHideDelay(HIDE_DELAY_MS);
        popover.setCloseOnEsc(true);
        popover.setCloseOnOutsideClick(true);
        popover.setPosition(PopoverPosition.BOTTOM_START);
        popover.addThemeVariants(PopoverVariant.NO_PADDING);
        popover.setWidth("min(36rem, calc(100vw - 1.5rem))");
        popover.addClassName("mto-format-popover");
        popover.addOpenedChangeListener(change -> {
            if (!change.isOpened()) {
                pinned = false;
            }
        });
    }

    Button trigger() {
        return trigger;
    }

    Popover popover() {
        return popover;
    }

    boolean isPinned() {
        return pinned;
    }

    /** Pone el detalle de otro formato: el texto del boton, su nombre accesible y lo que lleva dentro. */
    void show(ExportFormatDto format) {
        String title = format.titleOrName();
        trigger.setText("Que contiene «" + title + "»");
        trigger.setAriaLabel("Que contiene el formato " + title);
        popover.setAriaLabel("Formato " + title);
        popover.removeAll();
        popover.add(details(format));
    }

    static Div details(ExportFormatDto format) {
        String title = format.titleOrName();

        Span eyebrow = new Span("Formato de exportacion");
        eyebrow.addClassName("mto-format-pop__eyebrow");
        H4 heading = new H4(title);
        heading.addClassName("mto-format-pop__title");
        Div titles = new Div(eyebrow, heading);
        Div top = new Div(titles);
        top.addClassName("mto-format-pop__top");
        if (format.byDefault()) {
            Span byDefault = new Span("Por defecto");
            byDefault.setId("export-format-default");
            byDefault.addClassName("mto-format-pop__default");
            top.add(byDefault);
        }
        Div head = new Div(top);
        head.addClassName("mto-format-pop__head");
        if (format.summary() != null && !format.summary().isBlank()) {
            Paragraph summary = new Paragraph(format.summary());
            summary.addClassName("mto-format-pop__summary");
            head.add(summary);
        }

        Div body = new Div();
        body.addClassName("mto-format-pop__body");
        List<String> facts = format.facts();
        if (!facts.isEmpty()) {
            Div factList = new Div();
            factList.setId("export-format-facts");
            factList.addClassName("mto-format-pop__facts");
            factList.getElement().setAttribute("role", "list");
            factList.getElement().setAttribute("aria-label", "Como es el fichero");
            facts.forEach(fact -> {
                Span badge = new Span(fact);
                badge.addClassName("mto-format-pop__fact");
                badge.getElement().setAttribute("role", "listitem");
                factList.add(badge);
            });
            body.add(factList);
        }

        List<ExportFormatDto.Column> columns = format.columnsOrEmpty();
        if (!columns.isEmpty()) {
            H5 label = new H5((columns.size() == 1 ? "1 columna" : columns.size() + " columnas") + ", en el orden del fichero");
            label.addClassName("mto-format-pop__label");
            Div wrap = new Div(columnsTable(title, columns));
            wrap.addClassName("mto-format-pop__table-wrap");
            Div section = new Div(label, wrap);
            section.addClassName("mto-format-pop__section");
            body.add(section);
        }

        if (format.rowOrder() != null && !format.rowOrder().isBlank()) {
            Span order = new Span(format.rowOrder());
            Div line = new Div(VaadinIcon.SORT.create(), order);
            line.setId("export-format-order");
            line.addClassName("mto-format-pop__order");
            body.add(line);
        }

        if (format.sample() != null && !format.sample().isBlank()) {
            H5 label = new H5("Asi empieza el fichero");
            label.addClassName("mto-format-pop__label");
            Pre sample = new Pre(format.sample());
            sample.setId("export-format-sample");
            sample.addClassName("mto-format-pop__sample");
            sample.getElement().setAttribute("tabindex", "0");
            sample.getElement().setAttribute("aria-label", "Ejemplo del formato " + title);
            Div section = new Div(label, sample);
            section.addClassName("mto-format-pop__section");
            body.add(section);
        }

        List<String> notes = format.notesOrEmpty();
        if (!notes.isEmpty()) {
            UnorderedList list = new UnorderedList();
            list.setId("export-format-notes");
            list.addClassName("mto-format-pop__notes");
            notes.forEach(note -> list.add(new ListItem(note)));
            body.add(list);
        }

        Div content = new Div(head, body);
        content.setId("export-format-details");
        content.addClassName("mto-format-pop");
        return content;
    }

    private static NativeTable columnsTable(String title, List<ExportFormatDto.Column> columns) {
        NativeTable table = new NativeTable();
        table.setId("export-format-columns");
        table.addClassName("mto-format-pop__table");
        table.getElement().setAttribute("aria-label", "Columnas del formato " + title);
        NativeTableRow header = table.getHead().addRow();
        header.addHeaderCell().setText("#");
        header.getHeaderCells().getFirst().addClassName("mto-format-pop__index");
        header.addHeaderCell().setText("Columna");
        header.addHeaderCell().setText("Que es");
        header.addHeaderCell().setText("Ejemplo");
        header.getHeaderCells().getLast().addClassName("mto-format-pop__example-col");
        int index = 1;
        for (ExportFormatDto.Column column : columns) {
            NativeTableRow row = table.getBody().addRow();
            var number = row.addDataCell();
            number.setText(String.valueOf(index++));
            number.addClassName("mto-format-pop__index");

            Span name = new Span(column.name());
            name.addClassName("mto-format-pop__column");
            var nameCell = row.addDataCell();
            nameCell.add(name);
            if (column.example() != null && !column.example().isBlank()) {
                Span inline = new Span("p. ej. " + column.example());
                inline.addClassName("mto-format-pop__example-inline");
                nameCell.add(inline);
            }

            var description = row.addDataCell();
            description.setText(column.description() == null || column.description().isBlank() ? "—" : column.description());
            description.addClassName("mto-format-pop__description");

            var example = row.addDataCell();
            example.setText(column.example() == null || column.example().isBlank() ? "—" : column.example());
            example.addClassName("mto-format-pop__example-col");
        }
        return table;
    }
}
