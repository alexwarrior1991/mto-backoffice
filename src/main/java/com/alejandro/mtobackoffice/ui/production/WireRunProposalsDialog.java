package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.WireRunProposalDto;
import com.alejandro.mtobackoffice.client.dto.production.WireSystem;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.util.List;

/**
 * Los cantones que saldrian de los anclajes de una via, como en mto-frontend. Los calcula el servicio siguiendo
 * el diseno del OCS y no guarda nada; cada uno se da de alta con su boton, y el que ya existe no lo ofrece. Sin
 * codigo de anclaje cuentan los de la catenaria (sustentador e hilo de contacto, que son los que delimitan un
 * canton); con uno (AnFW, por ejemplo), los perfiles que lo llevan. Uno que el diseno no admite tal cual (mas de
 * 1.400 m) se propone igual, marcado «Revisar» con el motivo del servicio. Cada uno dice su sistema y se da de alta
 * con el: la rigida la saca el servicio de sus soportes, y lo que va con poste es del «Sistema» elegido (flexible o
 * tranviaria; con un codigo de anclaje, cualquiera).
 */
public class WireRunProposalsDialog extends Dialog {

    private final ProductionClients clients;
    private final Runnable created;
    private final ComboBox<RefItem> track;
    private final TextField anchorageCode = new TextField("Codigo de anclaje");
    private final Select<WireSystem> system = new Select<>();
    /** Los sistemas de catenaria que se proponen sin codigo de anclaje: la rigida la dicen sus soportes. */
    static final List<WireSystem> CATENARY = List.of(WireSystem.FLEXIBLE, WireSystem.TRAMWAY);
    private final Grid<WireRunProposalDto> grid = new Grid<>();

    public WireRunProposalsDialog(ProductionClients clients, ProductionNames names, RefItem initialTrack, Runnable created) {
        this.clients = clients;
        this.created = created;
        setHeaderTitle("Proponer cantones desde los anclajes");
        setCloseOnOutsideClick(false);
        setWidth("min(95vw, 900px)");

        track = Pickers.reference("Via", names.tracks(null));
        track.setId("wire-run-proposals-track");
        track.setValue(initialTrack);
        anchorageCode.setId("wire-run-proposals-anchorage");
        anchorageCode.setPlaceholder("Los de la catenaria");
        anchorageCode.setHelperText("Otro, por ejemplo AnFW");
        anchorageCode.setValueChangeMode(ValueChangeMode.LAZY);
        system.setLabel("Sistema");
        system.setId("wire-run-proposals-system");
        system.setItemLabelGenerator(WireSystem::label);
        offerSystems();
        track.addValueChangeListener(change -> load());
        anchorageCode.addValueChangeListener(change -> {
            offerSystems();
            load();
        });
        system.addValueChangeListener(change -> {
            if (change.isFromClient()) {
                load();
            }
        });
        HorizontalLayout filters = new HorizontalLayout(track, anchorageCode, system);
        filters.setAlignItems(FlexComponent.Alignment.BASELINE);

        grid.setId("wire-run-proposals-grid");
        grid.addColumn(WireRunProposalDto::code).setHeader("Canton").setKey("code").setAutoWidth(true);
        grid.addColumn(proposal -> proposal.systemOrDefault().label()).setHeader("Sistema").setKey("system").setAutoWidth(true);
        grid.addColumn(proposal -> proposal.startProfile() + " (kp " + ProductionFormats.number(proposal.startKp()) + ")").setHeader("Desde")
                .setKey("from").setAutoWidth(true);
        grid.addColumn(proposal -> proposal.endProfile() + " (kp " + ProductionFormats.number(proposal.endKp()) + ")").setHeader("Hasta")
                .setKey("to").setAutoWidth(true);
        grid.addColumn(proposal -> ProductionFormats.quantity(proposal.lengthM(), WorkUnit.METRE)).setHeader("Longitud").setKey("length")
                .setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::action)).setHeader("").setKey("action").setAutoWidth(true).setFlexGrow(0);
        grid.setAllRowsVisible(true);
        add(filters, grid, new Span("Dos cantones consecutivos se solapan: cada uno va del primer anclaje de un solape al segundo del siguiente. "
                + "En las estaciones no se proponen: dalos de alta a mano. La longitud es la distancia entre los dos kp: corrigela con "
                + "la del hilo si no coincide."));
        getFooter().add(new Button("Cerrar", click -> close()));
        load();
    }

    private Component action(WireRunProposalDto proposal) {
        if (proposal.alreadyExists()) {
            Span exists = new Span("Ya existe");
            exists.getElement().getThemeList().add("badge contrast");
            return exists;
        }
        if (proposal.warning() != null && !proposal.warning().isBlank()) {
            // Se propone igual, marcado: el motivo del servicio, en el tooltip.
            Span review = new Span("Revisar");
            review.setId("wire-run-proposal-review-" + proposal.code());
            review.getElement().getThemeList().add("badge warning");
            review.getElement().setAttribute("title", proposal.warning());
            HorizontalLayout both = new HorizontalLayout(review, Screens.rowButton("wire-run-proposal-create-" + proposal.code(), VaadinIcon.PLUS,
                    "Dar de alta " + proposal.code(), click -> create(proposal)));
            both.setAlignItems(FlexComponent.Alignment.CENTER);
            return both;
        }
        return Screens.rowButton("wire-run-proposal-create-" + proposal.code(), VaadinIcon.PLUS, "Dar de alta " + proposal.code(),
                click -> create(proposal));
    }

    private void create(WireRunProposalDto proposal) {
        try {
            clients.wireRuns().create(proposal.toRequest());
            Screens.success("Dado de alta el canton " + proposal.code());
            created.run();
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        load();
    }

    private String code() {
        return anchorageCode.getValue() == null || anchorageCode.getValue().isBlank() ? null : anchorageCode.getValue().trim();
    }

    /** Sin codigo de anclaje, flexible o tranviaria; con el, todos. Lo elegido se queda si se sigue ofreciendo. */
    private void offerSystems() {
        List<WireSystem> offered = code() == null ? CATENARY : WireSystem.selectable();
        WireSystem chosen = system.getValue();
        system.setItems(offered);
        system.setValue(chosen != null && offered.contains(chosen) ? chosen : WireSystem.FLEXIBLE);
        system.setHelperText(code() == null ? "El de los tramos con poste; la rigida la dicen sus soportes" : "El de los tramos propuestos");
    }

    private void load() {
        if (track.getValue() == null) {
            grid.setItems(List.of());
            return;
        }
        try {
            // El de siempre (flexible) no viaja: lo pone el servicio.
            WireSystem asked = system.getValue() == null || system.getValue() == WireSystem.FLEXIBLE ? null : system.getValue();
            grid.setItems(clients.wireRuns().proposals(track.getValue().id(), code(), asked));
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            grid.setItems(List.of());
        }
    }
}
