package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.MaterialUsageRequest;
import com.alejandro.mtobackoffice.client.dto.stock.MaterialSummaryDto;
import com.alejandro.mtobackoffice.client.dto.stock.WarehouseSummaryDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.stock.StockPickers;
import com.alejandro.mtobackoffice.ui.support.Numbers;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.binder.ValueContext;

/**
 * Apuntar en un borrador el material gastado, como en mto-frontend: un material y un almacen de mto-stock,
 * buscados alli (solo lo activo), y cuanto (mayor que cero, 13 enteros y 6 decimales, la columna del
 * almacen). Nada sale del almacen hasta que el parte se envia. Lo evidente se comprueba antes de llamar.
 */
public class AddMaterialDialog extends Dialog {

    public static final String SAVE_ID = "report-material-save";
    static final int NOTES_LENGTH = 500;

    public AddMaterialDialog(DailyReportDto report, ProductionClients clients, Runnable saved) {
        setHeaderTitle("Material gastado en " + report.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 520px)");

        ComboBox<MaterialSummaryDto> material = StockPickers.material("Material", clients.materials());
        material.setId("report-material-material");
        material.setWidthFull();
        ComboBox<WarehouseSummaryDto> warehouse = StockPickers.warehouse("Almacen", clients.warehouses());
        warehouse.setId("report-material-warehouse");
        warehouse.setWidthFull();
        BigDecimalField quantity = new BigDecimalField("Cantidad");
        quantity.setId("report-material-quantity");
        material.addValueChangeListener(change -> quantity.setHelperText(change.getValue() == null || change.getValue().unitOfMeasure() == null
                ? null : "En " + change.getValue().unitOfMeasure()));
        TextArea notes = new TextArea("Notas");
        notes.setId("report-material-notes");
        notes.setMaxLength(NOTES_LENGTH);
        notes.setWidthFull();
        VerticalLayout layout = new VerticalLayout(material, warehouse, quantity, notes,
                new Span("Sale del almacen cuando el parte se envia, contra el proyecto de su paquete."));
        layout.setPadding(false);
        add(layout);

        Button save = new Button("Apuntar", click -> {
            boolean valid = check(material, material.getValue() == null ? "El material es obligatorio" : null);
            valid &= check(warehouse, warehouse.getValue() == null ? "El almacen es obligatorio" : null);
            ValidationResult amount = quantity.getValue() == null ? ValidationResult.error("La cantidad es obligatoria")
                    : Numbers.positiveQuantity().apply(quantity.getValue(), new ValueContext(quantity));
            valid &= check(quantity, amount.isError() ? amount.getErrorMessage() : null);
            if (!valid) {
                return;
            }
            try {
                clients.reports().addMaterial(report.id(), new MaterialUsageRequest(material.getValue().id(), warehouse.getValue().id(),
                        quantity.getValue(), notes.getValue() == null || notes.getValue().isBlank() ? null : notes.getValue().trim()));
                close();
                Screens.success("Material apuntado");
                saved.run();
            } catch (BackofficeApiException failure) {
                UiErrors.show(failure);
            }
        });
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    private static boolean check(HasValidation field, String problem) {
        field.setInvalid(problem != null);
        field.setErrorMessage(problem);
        return problem == null;
    }
}
