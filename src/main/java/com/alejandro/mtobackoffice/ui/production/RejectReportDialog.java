package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.RejectRequest;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.textfield.TextArea;

import java.util.function.Consumer;

/** Rechazar un parte enviado: con su motivo, obligatorio, vuelve a borrador para que el equipo lo corrija. */
public class RejectReportDialog extends Dialog {

    public static final String CONFIRM_ID = "report-reject-confirm";
    static final int REASON_LENGTH = 500;

    public RejectReportDialog(DailyReportDto report, ProductionClients clients, Consumer<DailyReportDto> rejected) {
        setHeaderTitle("Rechazar " + report.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 520px)");
        TextArea reason = new TextArea("Motivo");
        reason.setId("report-reject-reason");
        reason.setMaxLength(REASON_LENGTH);
        reason.setRequiredIndicatorVisible(true);
        reason.setWidthFull();
        add(new Paragraph("El parte vuelve a borrador y lo que tenia registrado deja de contar en el avance hasta que se envie otra vez."), reason);

        Button confirm = new Button("Rechazar", click -> {
            if (reason.getValue() == null || reason.getValue().isBlank()) {
                reason.setInvalid(true);
                reason.setErrorMessage("El motivo es obligatorio");
                return;
            }
            reason.setInvalid(false);
            try {
                DailyReportDto result = clients.reports().reject(report.id(), new RejectRequest(reason.getValue().trim()));
                close();
                Screens.success("Rechazado el parte " + report.code());
                rejected.accept(result);
            } catch (BackofficeApiException failure) {
                UiErrors.show(failure);
            }
        });
        confirm.setId(CONFIRM_ID);
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        getFooter().add(new Button("Volver", click -> close()), confirm);
    }
}
