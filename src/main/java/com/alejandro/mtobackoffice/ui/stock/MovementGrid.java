package com.alejandro.mtobackoffice.ui.stock;

import com.alejandro.mtobackoffice.client.dto.stock.MovementDto;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.spring.security.AuthenticationContext;

/** Las columnas del libro de movimientos, las mismas en la pantalla del libro y en la ficha de un material. */
public class MovementGrid extends Grid<MovementDto> {

    public MovementGrid(boolean withMaterial, AuthenticationContext authentication) {
        StockOrigins origins = new StockOrigins(authentication);
        addColumn(dto -> StockFormats.dateTime(dto.occurredAt())).setHeader("Fecha").setKey("occurredAt").setSortProperty("occurredAt").setSortable(true).setAutoWidth(true);
        addColumn(dto -> dto.type() == null ? "" : dto.type().label()).setHeader("Tipo").setKey("type").setAutoWidth(true);
        if (withMaterial) {
            addColumn(dto -> dto.material() == null ? "" : dto.material().label()).setHeader("Material").setKey("material").setWidth(StockFormats.MATERIAL_WIDTH).setFlexGrow(1).setResizable(true);
        }
        addColumn(dto -> dto.warehouse() == null ? "" : dto.warehouse().code()).setHeader("Almacen").setKey("warehouse").setAutoWidth(true);
        addColumn(dto -> StockFormats.quantity(dto.signedQuantity())).setHeader("Cantidad").setKey("quantity").setSortProperty("quantity").setSortable(true).setAutoWidth(true);
        // Codigo y nombre, como en todo el almacen. Un nombre largo no ensancha la columna: se corta, y el tooltip lo dice entero.
        addColumn(MovementGrid::counterpart).setHeader("Proveedor / proyecto").setKey("counterpart")
                .setTooltipGenerator(MovementGrid::counterpart).setWidth(StockFormats.REFERENCE_WIDTH).setFlexGrow(1).setResizable(true);
        addColumn(new ComponentRenderer<>(dto -> origins.cell(dto.origin()))).setHeader(StockOrigins.HEADER).setKey(StockOrigins.COLUMN).setAutoWidth(true);
        addColumn(dto -> dto.reservation() == null ? "" : StockFormats.quantity(dto.reservation().quantity()) + " reservados")
                .setHeader("Reserva").setKey("reservation").setAutoWidth(true);
        addColumn(dto -> dto.externalReference() == null ? "" : dto.externalReference()).setHeader("Referencia").setKey("externalReference").setAutoWidth(true);
        addColumn(dto -> dto.audit() == null || dto.audit().createdBy() == null ? "" : dto.audit().createdBy()).setHeader("Por").setKey("createdBy").setAutoWidth(true);
        setMultiSort(false);
    }

    /** El proveedor de una entrada o el proyecto de lo demas, con su codigo y su nombre; sin ninguno, nada. */
    static String counterpart(MovementDto dto) {
        return dto.supplier() != null ? StockFormats.reference(dto.supplier().code(), dto.supplier().name()) : StockFormats.reference(dto.project());
    }
}
