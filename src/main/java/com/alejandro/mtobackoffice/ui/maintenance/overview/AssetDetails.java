package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Defect;
import com.alejandro.mtobackoffice.ui.maintenance.DefectDetailView;
import com.alejandro.mtobackoffice.ui.maintenance.OrderDetailView;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.DescriptionList;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Section;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.router.RouterLink;

import java.time.Instant;

/** Lo que se sabe de lo pulsado en el mapa: como va, cuando se reviso y cuando toca, y sus defectos, cada uno con su enlace. */
class AssetDetails extends Section {

    AssetDetails(TrackAssets.Details asset) {
        String title = asset.type().label() + " " + asset.name();
        addClassName("mto-ov-details");
        setId("map-asset");
        getElement().setAttribute("aria-label", title);
        add(new Div(new H4(title), facts(asset)), defects(asset));
    }

    private static DescriptionList facts(TrackAssets.Details asset) {
        DescriptionList facts = new DescriptionList();
        addFact(facts, "KP", OverviewTexts.kp(asset.kp()));
        addFact(facts, "Mensulas", asset.cantilevers() == null ? "" : String.valueOf(asset.cantilevers()));
        if (asset.state() != null) {
            addFact(facts, "Estado", asset.state().label());
            addFact(facts, "Ultima revision", asset.lastCheckedOn() == null ? "Nunca" : Formats.date(asset.lastCheckedOn()));
            addFact(facts, "Proxima", asset.dueOn() == null ? "" : Formats.date(asset.dueOn()));
        }
        return facts;
    }

    private static void addFact(DescriptionList facts, String term, String value) {
        if (!value.isEmpty()) {
            facts.add(new DescriptionList.Term(term), new DescriptionList.Description(value));
        }
    }

    private static Component defects(TrackAssets.Details asset) {
        if (asset.defects().isEmpty()) {
            Paragraph none = new Paragraph("Sin defectos en el periodo.");
            none.addClassName("mto-ov-hint");
            return none;
        }
        UnorderedList list = new UnorderedList();
        list.addClassName("mto-ov-defects");
        asset.defects().forEach(defect -> list.add(row(defect)));
        return list;
    }

    private static ListItem row(Defect defect) {
        Span code = new Span(defect.code());
        code.addClassName("mto-ov-strong");
        RouterLink open = new RouterLink("Abrir defecto", DefectDetailView.class, DefectDetailView.parametersOf(defect.id()));
        open.getElement().setAttribute("aria-label", "Abrir el defecto " + defect.code());
        Div links = head(open);
        if (defect.orderId() != null) {
            links.add(new RouterLink("Orden " + defect.orderCode(), OrderDetailView.class, OrderDetailView.parametersOf(defect.orderId())));
        }
        ListItem item = new ListItem(head(code, severity(defect), new Span(defect.status().label())), new Paragraph(defect.description()),
                new Paragraph(history(defect)), links);
        item.addClassName("mto-ov-defect");
        return item;
    }

    private static Div head(Component... parts) {
        Div head = new Div(parts);
        head.addClassName("mto-ov-defect-head");
        return head;
    }

    /** La gravedad con su color en el borde, y de fondo mientras siga abierto; el texto no lleva nunca el color del dato. */
    private static Span severity(Defect defect) {
        Span badge = new Span(defect.severity().label());
        String color = OverviewColors.of(defect.severity());
        badge.addClassName("mto-ov-badge");
        badge.getStyle().set("border-color", color).set("color", "#263238").set("background", defect.open() ? color + "26" : "#fff");
        return badge;
    }

    private static String history(Defect defect) {
        if (!defect.open()) {
            return "Resuelto el " + day(defect.resolvedAt()) + ", en " + OverviewTexts.days(defect.days());
        }
        String repair = defect.repairPlannedDate() == null ? "" : " · reparar el " + Formats.date(defect.repairPlannedDate());
        return "Abierto el " + day(defect.detectedAt()) + ", hace " + OverviewTexts.days(defect.days()) + repair;
    }

    private static String day(Instant instant) {
        return instant == null ? "" : Formats.date(Formats.toLocalDateTime(instant).toLocalDate());
    }
}
