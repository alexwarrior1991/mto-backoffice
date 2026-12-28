package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.MarkingRequest;
import com.alejandro.mtobackoffice.client.dto.production.MarkingStatusDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunProposalDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunsFromProposalsDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunsFromProposalsRequest;
import com.alejandro.mtobackoffice.client.dto.production.WorkStage;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.LazyPanel;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Marcar por actividad, como en mto-frontend: cada una con lo que lleva y lo que le falta en las vias elegidas, y «Al 100 %»
 * para darla por hecha en todas ellas; tambien una fase entera, o todo. Se confirma diciendo cuanto se marca y que se
 * deja como esta (lo de un parte en borrador). «Elegir postes» lleva al apartado uno a uno con esa actividad.
 *
 * <p>Las cifras son del servicio. Una via sin cantones no tiene nada que marcar en tendido: se dice, y se crean ahi mismo
 * los que propone el servicio.</p>
 */
class MarkByActivityPanel extends LazyPanel {

    private final MarkingScope scope;
    private final Consumer<MarkingStatusDto.Activity> pick;
    /** Lo que no salio de crear los cantones propuestos: sigue a la vista al releer. */
    private String leftover = "";

    MarkByActivityPanel(MarkingScope scope, Consumer<MarkingStatusDto.Activity> pick) {
        this.scope = scope;
        this.pick = pick;
        setId("mark-activities");
    }

    @Override
    protected void load() {
        removeAll();
        MarkingStatusDto status;
        try {
            status = scope.clients().markings().status(scope.packageId(), scope.trackIds());
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            Button retry = new Button("Reintentar", VaadinIcon.REFRESH.create(), click -> reload());
            retry.setId("mark-retry");
            add(new Span("No se ha podido leer el avance: " + UiErrors.message(failure)), retry);
            return;
        }
        if (status.activities().isEmpty()) {
            add(new Span("No hay nada que construir ahi todavia: republica los perfiles en Trabajos."));
        }
        if (!status.tracksWithoutWireRuns().isEmpty() || !leftover.isEmpty()) {
            add(withoutWireRuns(status.tracksWithoutWireRuns()));
        }
        // Una fase que no se conoce, o una actividad que no la dice, al final.
        for (WorkStage stage : WorkStage.values()) {
            List<MarkingStatusDto.Activity> activities = status.activities().stream()
                    .filter(activity -> (activity.stage() == null ? WorkStage.UNKNOWN : activity.stage()) == stage).toList();
            if (!activities.isEmpty()) {
                add(stage(stage, activities));
            }
        }
        List<MarkingStatusDto.Activity> pending = status.activities().stream().filter(MarkingStatusDto.Activity::isPending).toList();
        if (pending.size() > 1) {
            Button all = new Button("Todo al 100 %", VaadinIcon.CHECK.create(), click -> ask("todo", pending));
            all.setId("mark-all");
            add(all);
        }
    }

    private Component stage(WorkStage stage, List<MarkingStatusDto.Activity> activities) {
        H3 title = new H3(stage.label());
        HorizontalLayout heading = new HorizontalLayout(title);
        heading.setWidthFull();
        heading.setAlignItems(FlexComponent.Alignment.CENTER);
        heading.expand(title);
        List<MarkingStatusDto.Activity> pending = activities.stream().filter(MarkingStatusDto.Activity::isPending).toList();
        if (activities.size() > 1) {
            Button all = new Button("Toda la fase al 100 %", VaadinIcon.CHECK.create(), click -> ask("toda la fase " + stage.label(), pending));
            all.setId("mark-stage-" + stage.name());
            all.addThemeVariants(ButtonVariant.LUMO_SMALL);
            all.setEnabled(!pending.isEmpty());
            heading.add(all);
        }
        Div lines = new Div();
        lines.addClassName("mto-lines");
        activities.forEach(activity -> lines.add(line(activity)));
        Div section = new Div(heading, lines);
        section.setId("mark-activities-" + stage.name());
        section.setWidthFull();
        return section;
    }

    private Component line(MarkingStatusDto.Activity activity) {
        Span name = new Span(activity.name());
        name.addClassName("mto-line-name");
        Span details = new Span(ProductionFormats.join(ProductionFormats.doneOfTotal(activity.done(), activity.total(), activity.unit()),
                Marks.orZero(activity.manual()).signum() == 0 ? null : ProductionFormats.quantity(activity.manual(), activity.unit()) + " a mano",
                Marks.orZero(activity.draft()).signum() == 0 ? null : ProductionFormats.quantity(activity.draft(), activity.unit()) + " en un parte en borrador"));
        details.setId("mark-details-" + activity.code());
        details.addClassName("mto-line-details");
        Div text = new Div(name, details);
        text.addClassName("mto-line-text");

        Button complete = new Button("Al 100 %", VaadinIcon.CHECK.create(), click -> ask(activity.name(), List.of(activity)));
        complete.setId("mark-complete-" + activity.code());
        complete.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        complete.setAriaLabel("Al 100 %: " + activity.name());
        complete.setEnabled(activity.isPending());
        Div buttons = new Div(complete);
        buttons.addClassName("mto-line-buttons");
        Marks.Kind kind = Marks.Kind.of(activity.scope());
        if (kind != null) {
            Button choose = new Button("Elegir " + kind.many(), VaadinIcon.CURSOR.create(), click -> pick.accept(activity));
            choose.setId("mark-pick-" + activity.code());
            choose.addThemeVariants(ButtonVariant.LUMO_SMALL);
            choose.setAriaLabel("Elegir " + kind.many() + ": " + activity.name());
            buttons.add(choose);
        }
        Div line = new Div(text, ProgressView.bar(activity.ratio()), buttons);
        line.addClassName("mto-line");
        return line;
    }

    private void ask(String what, List<MarkingStatusDto.Activity> activities) {
        String where = scope.trackIds().isEmpty() ? "todas las vias del paquete"
                : scope.trackIds().stream().map(scope.names()::trackName).collect(Collectors.joining(", "));
        String draft = Marks.draftText(activities);
        Screens.confirm("Marcar " + what + " al 100 %", "Se marca como hecho lo que falta en " + where + ": " + Marks.pendingText(activities)
                        + (activities.size() > 1 ? " en " + activities.size() + " actividades" : "") + "."
                        + (draft.isEmpty() ? "" : " En partes en borrador hay " + draft + ", que no se tocan.")
                        + " Cuenta en el avance desde ahora, y se puede deshacer en «" + MarkProgressView.HISTORY_TAB + "».",
                "Marcar como hecho", () -> {
                    scope.mark(this, MarkingRequest.everything(scope.packageId(), scope.trackIds(),
                            activities.stream().map(MarkingStatusDto.Activity::code).toList(), scope.notes().get()), false);
                    reload();
                });
    }

    /** Las vias sin cantones: sin ellos no hay sobre que medir el tendido. Se crean de una vez los que propone el servicio. */
    private Component withoutWireRuns(List<Long> trackIds) {
        Div notice = new Div();
        notice.setId("mark-without-wire-runs");
        notice.addClassName("mto-notice");
        notice.getElement().setAttribute("role", "alert");
        if (!trackIds.isEmpty()) {
            notice.add(new Span("El tendido se mide sobre cantones, y " + trackIds.stream().map(scope.names()::trackName).collect(Collectors.joining(", "))
                    + (trackIds.size() == 1 ? " no tiene" : " no tienen")
                    + " ninguno: hasta darlos de alta no se puede marcar. El servicio los propone desde los anclajes."));
        }
        if (!leftover.isEmpty()) {
            notice.add(new Span(leftover));
        }
        Div buttons = new Div();
        buttons.addClassName("mto-line-buttons");
        if (!trackIds.isEmpty()) {
            Button create = new Button("Crear los cantones propuestos", VaadinIcon.MAGIC.create(), click -> createWireRuns(trackIds));
            create.setId("mark-create-wire-runs");
            create.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            create.setDisableOnClick(true);
            buttons.add(create);
        }
        buttons.add(new RouterLink("Darlos de alta en Cantones", WireRunsView.class));
        notice.add(buttons);
        return notice;
    }

    private void createWireRuns(List<Long> trackIds) {
        leftover = "";
        try {
            WireRunsFromProposalsDto result = scope.clients().wireRuns().createFromProposals(new WireRunsFromProposalsRequest(trackIds));
            if (!result.created().isEmpty()) {
                Screens.success("Dados de alta " + Marks.Kind.WIRE_RUN.count(result.created().size()) + ". Ya se puede marcar su tendido.");
            }
            leftover = String.join(" ", List.of(
                    result.toReview().isEmpty() ? "" : "Por revisar, sin dar de alta: " + result.toReview().stream().map(this::review)
                            .collect(Collectors.joining("; ")) + ".",
                    result.skipped().isEmpty() ? "" : "De los anclajes de " + result.skipped().stream().map(scope.names()::trackName)
                            .collect(Collectors.joining(", ")) + " no sale ninguno.")).trim();
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        scope.changed().accept(this);
        reload();
    }

    private String review(WireRunProposalDto proposal) {
        return proposal.code() + " de " + scope.names().trackName(proposal.trackId()) + " ("
                + (proposal.warning() == null ? "ya hay uno con ese codigo" : proposal.warning()) + ")";
    }
}
