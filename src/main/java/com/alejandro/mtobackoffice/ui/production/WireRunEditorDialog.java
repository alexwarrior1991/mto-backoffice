package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.production.WireRunDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.production.WireSystem;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.ValidationApiException;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Numbers;
import com.alejandro.mtobackoffice.ui.support.Required;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Alta y modificacion de un canton. Su via no cambia despues del alta. Sin longitud, el servicio pone la
 * distancia entre los dos kp; el kp final no es anterior al inicial y la longitud es mayor que cero (lo
 * evidente, antes de llamar; los kp, con signo, 9 enteros y 3 decimales). Un codigo repetido en la via es el
 * 409 {@code WRN-409}, con el dialogo abierto. La modificacion manda lo que cambio y la version leida.
 */
public class WireRunEditorDialog extends Dialog {

    public static final String SAVE_ID = "wire-run-save";
    static final int CODE_LENGTH = 40;
    static final int NOTES_LENGTH = 500;

    private final Binder<WireRunForm> binder = new Binder<>(WireRunForm.class);
    private final WireRunForm form;

    public WireRunEditorDialog(WireRunDto existing, ProductionClients clients, ProductionNames names, RefItem initialTrack, Runnable saved) {
        boolean creating = existing == null;
        this.form = WireRunForm.of(existing, initialTrack);
        setHeaderTitle(creating ? "Nuevo canton" : "Modificar " + existing.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 640px)");

        TextField code = new TextField("Codigo");
        code.setId("wire-run-code");
        code.setMaxLength(CODE_LENGTH);
        code.setHelperText("Unico en su via");
        BigDecimalField startKp = new BigDecimalField("KP inicial");
        startKp.setId("wire-run-start-kp");
        startKp.setHelperText("En metros, como en Infraestructura");
        BigDecimalField endKp = new BigDecimalField("KP final");
        endKp.setId("wire-run-end-kp");
        BigDecimalField lengthM = new BigDecimalField("Longitud (m)");
        lengthM.setId("wire-run-length");
        lengthM.setHelperText(creating ? "Vacia, la distancia entre los dos kp" : "Sobre ella se miden los metros registrados");
        TextArea notes = new TextArea("Notas");
        notes.setId("wire-run-notes");
        notes.setMaxLength(NOTES_LENGTH);

        binder.forField(code).asRequired(Required.text("El codigo es obligatorio")).bind("code");
        binder.forField(startKp).asRequired("El kp inicial es obligatorio").withValidator(Numbers.kp()).bind("startKp");
        Binder.Binding<WireRunForm, BigDecimal> end = binder.forField(endKp).asRequired("El kp final es obligatorio").withValidator(Numbers.kp())
                .withValidator(value -> value == null || startKp.getValue() == null || value.compareTo(startKp.getValue()) >= 0,
                        "No puede ser anterior al kp inicial")
                .bind("endKp");
        startKp.addValueChangeListener(change -> {
            if (endKp.getValue() != null) {
                end.validate();
            }
        });
        Binder.BindingBuilder<WireRunForm, BigDecimal> length = binder.forField(lengthM);
        if (!creating) {
            length = length.asRequired("La longitud es obligatoria");
        }
        length.withValidator(value -> value == null || value.signum() > 0, "Tiene que ser mayor que cero").withValidator(Numbers.digits(9, 3))
                .bind("lengthM");
        binder.forField(notes).bind("notes");

        FormLayout layout = new FormLayout(code);
        layout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("480px", 2));
        if (creating) {
            ComboBox<RefItem> track = Pickers.reference("Via", names.tracks(null));
            track.setId("wire-run-track");
            binder.forField(track).asRequired("La via es obligatoria").bind("trackId");
            layout.add(track);
        } else {
            TextField track = new TextField("Via");
            track.setValue(names.trackName(existing.trackId()));
            track.setReadOnly(true);
            track.setHelperText("No cambia");
            layout.add(track);
        }
        Select<WireSystem> system = new Select<>();
        system.setLabel("Sistema");
        system.setId("wire-run-system");
        // Uno que esta aplicacion no conoce se sigue viendo, para que guardar no lo cambie.
        List<WireSystem> systems = new ArrayList<>(WireSystem.selectable());
        if (!systems.contains(form.getSystem())) {
            systems.add(form.getSystem());
        }
        system.setItems(systems);
        system.setItemLabelGenerator(WireSystem::label);
        system.setHelperText(creating ? "De el depende que actividades de tendido se registran en el tramo"
                : "Solo cambia mientras el tramo no tenga avance registrado");
        binder.forField(system).bind("system");
        layout.add(system, startKp, endKp, lengthM, notes);
        layout.setColspan(notes, 2);
        if (!creating) {
            Checkbox enabled = new Checkbox("Activo");
            enabled.setId("wire-run-enabled");
            enabled.setHelperText("Desactivado no se ofrece al registrar ni cuenta en el avance");
            binder.forField(enabled).bind("enabled");
            layout.add(enabled);
        }
        add(layout);
        binder.readBean(form);

        Button save = new Button("Guardar", click -> save(existing, clients, saved));
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    private void save(WireRunDto existing, ProductionClients clients, Runnable saved) {
        if (!binder.writeBeanIfValid(form)) {
            return;
        }
        try {
            WireRunDto result;
            if (existing == null) {
                result = clients.wireRuns().create(form.toRequest());
            } else {
                MergePatch<WireRunUpdateRequest> patch = form.toPatch(existing);
                if (patch.changesNothing()) {
                    close();
                    return;
                }
                result = clients.wireRuns().update(existing.id(), patch);
            }
            close();
            Screens.success("Guardado el canton " + result.code());
            saved.run();
        } catch (ValidationApiException validation) {
            Screens.showValidation(binder, validation);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
