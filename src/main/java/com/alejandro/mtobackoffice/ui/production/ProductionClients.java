package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.production.DailyReportClient;
import com.alejandro.mtobackoffice.client.production.ProductionCatalogClient;
import com.alejandro.mtobackoffice.client.production.ProgressClient;
import com.alejandro.mtobackoffice.client.production.ProgressMarkingClient;
import com.alejandro.mtobackoffice.client.production.WireRunClient;
import com.alejandro.mtobackoffice.client.stock.MaterialClient;
import com.alejandro.mtobackoffice.client.stock.WarehouseClient;
import org.springframework.stereotype.Component;

/**
 * Los clientes que usan las pantallas de produccion, juntos, como {@code ResourcesClients}. Los de
 * mto-configuration son para nombrar lo que mto-production solo guarda como id ({@link ProductionNames}), y
 * los dos de mto-stock, para elegir el material y el almacen de una linea de material y nombrar su almacen.
 */
@Component
public record ProductionClients(ProgressClient progress, ProgressMarkingClient markings, DailyReportClient reports, WireRunClient wireRuns, ProductionCatalogClient catalog,
                                MaterialClient materials, WarehouseClient warehouses,
                                ExecutionPackageClient packages, StationClient stations, TrackClient tracks, BusinessEntityClient companies) {
}
