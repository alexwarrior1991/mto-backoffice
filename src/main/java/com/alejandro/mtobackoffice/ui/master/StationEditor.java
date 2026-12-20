package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.configuration.MasterResource;
import com.alejandro.mtobackoffice.client.dto.master.StationDto;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.converter.Converter;
import com.vaadin.flow.data.binder.Result;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Alta o modificacion de una estacion: su codigo ({@code name}), su nombre completo ({@code fullName},
 * opcional: vacio viaja a {@code null}) y su paquete. Sus tres colecciones de hijos no se tocan aqui.
 */
public class StationEditor extends MasterEditorDialog<StationDto> {

    static final int NAME_MAX_LENGTH = 200;

    public StationEditor(StationDto dto, ReferenceCatalog catalog,
                         Function<StationDto, StationDto> saver, Consumer<StationDto> onSaved) {
        super(MasterResource.STATIONS, StationDto.class, dto, saver, onSaved);

        TextField name = text("Codigo", NAME_MAX_LENGTH, true);
        name.setId("station-name");
        TextField fullName = text("Nombre", NAME_MAX_LENGTH, false);
        fullName.setId("station-full-name");
        fullName.setHelperText("El nombre completo de la estacion");
        ComboBox<RefItem> executionPackage = Pickers.reference("Paquete de ejecucion", catalog.packages());
        executionPackage.setRequiredIndicatorVisible(true);

        binder.forField(name).asRequired("El codigo es obligatorio").bind("name");
        binder.forField(fullName).withConverter(blankToNull()).bind("fullName");
        binder.forField(executionPackage).asRequired("El paquete de ejecucion es obligatorio")
                .withConverter(Pickers.refToId(catalog::packageRef)).bind("executionPackageId");

        form.add(name, fullName, executionPackage);
        ready();
    }

    /** Lo escrito sin los espacios de los lados; en blanco, {@code null}, que es quitarlo. */
    private static Converter<String, String> blankToNull() {
        return Converter.from(
                value -> Result.ok(value == null || value.isBlank() ? null : value.strip()),
                value -> value == null ? "" : value);
    }
}
