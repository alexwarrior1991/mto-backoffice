package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.MarkingDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.alejandro.mtobackoffice.ui.support.LazyPages;
import com.alejandro.mtobackoffice.ui.support.LazyPanel;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.data.renderer.ComponentRenderer;

import java.math.BigDecimal;
import java.util.List;

/** Lo marcado a mano en un paquete, lo mas reciente primero, con quien y cuando; cada marca se deshace entera. */
class MarkingHistoryPanel extends LazyPanel {

    static final int PAGE_SIZE = 20;
    /** Una marca de un paquete entero toca decenas de vias: se nombran las primeras. */
    private static final int NAMES_SHOWN = 4;

    private final MarkingScope scope;
    private final Grid<MarkingDto> grid = new Grid<>();
    private LazyPages<MarkingDto> pages;

    MarkingHistoryPanel(MarkingScope scope) {
        this.scope = scope;
        grid.setId("markings-grid");
        grid.addColumn(marking -> Formats.dateTime(marking.markedAt())).setHeader("Cuando").setKey("when").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(MarkingDto::markedBy).setHeader("Quien").setKey("who").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(marking -> some(marking.trackIds().stream().map(scope.names()::trackName).toList())).setHeader("Vias").setKey("tracks").setWidth("9rem");
        grid.addColumn(MarkingHistoryPanel::activities).setHeader("Actividades").setKey("activities").setWidth("12rem").setFlexGrow(2);
        grid.addColumn(marking -> amount(marking.elements(), marking.metres())).setHeader("Marcado").setKey("amount").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(marking -> marking.isUndone() ? "Deshecho por " + marking.undoneBy() : amount(marking.remainingElements(), marking.remainingMetres()))
                .setHeader("Sigue puesto").setKey("left").setWidth("13rem");
        grid.addColumn(marking -> marking.notes() == null ? "" : marking.notes()).setHeader("Nota").setKey("notes").setWidth("10rem");
        grid.addColumn(new ComponentRenderer<>(this::actions)).setHeader("").setKey("actions").setAutoWidth(true).setFlexGrow(0).setFrozenToEnd(true);
        grid.setPageSize(PAGE_SIZE);
        grid.setEmptyStateText("Todavia no se ha marcado nada a mano en este paquete.");
        // Las actividades y la nota se parten en lineas: cuanto se marco y cuanto sigue puesto quedan a la vista.
        grid.addThemeVariants(GridVariant.LUMO_WRAP_CELL_CONTENT, GridVariant.LUMO_COMPACT);
        grid.setWidthFull();
        grid.setHeight("min(60vh, 40rem)");
        add(new Span("Deshacer quita del avance lo que siga puesto de esa marca. Lo de los partes diarios no se toca."), grid);
    }

    @Override
    protected void load() {
        if (pages == null) {
            pages = LazyPages.of(grid, (offset, limit, sort) ->
                    LazyPages.Page.of(scope.clients().markings().search(scope.packageId(), offset / limit, limit)));
        } else {
            pages.refresh();
        }
    }

    private Component actions(MarkingDto marking) {
        if (marking.isUndone()) {
            return new Span();
        }
        Button undo = Screens.rowButton("marking-undo-" + marking.id(), VaadinIcon.ARROW_BACKWARD,
                "Deshacer lo marcado el " + Formats.dateTime(marking.markedAt()), click -> Screens.confirm("Deshacer lo marcado",
                        "Vuelve a quedar pendiente lo que siga puesto de " + activities(marking) + ": "
                                + amount(marking.remainingElements(), marking.remainingMetres()) + ". La marca sigue en la lista, con quien la deshizo.",
                        "Deshacer", () -> undo(marking)));
        undo.addThemeVariants(ButtonVariant.LUMO_ERROR);
        return undo;
    }

    private void undo(MarkingDto marking) {
        try {
            scope.clients().markings().undo(marking.id());
            Screens.success("Deshecho: vuelve a estar pendiente");
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        scope.changed().accept(this);
        reload();
    }

    private static String activities(MarkingDto marking) {
        return some(marking.activities().stream().map(MarkingDto.Activity::name).toList());
    }

    private static String some(List<String> names) {
        return names.size() <= NAMES_SHOWN ? String.join(", ", names)
                : String.join(", ", names.subList(0, NAMES_SHOWN)) + " y " + (names.size() - NAMES_SHOWN) + " mas";
    }

    private static String amount(BigDecimal elements, BigDecimal metres) {
        String text = ProductionFormats.join(Marks.orZero(elements).signum() == 0 ? null : ProductionFormats.quantity(elements, WorkUnit.UNIT),
                Marks.orZero(metres).signum() == 0 ? null : ProductionFormats.quantity(metres, WorkUnit.METRE));
        return text.isEmpty() ? "0" : text;
    }
}
