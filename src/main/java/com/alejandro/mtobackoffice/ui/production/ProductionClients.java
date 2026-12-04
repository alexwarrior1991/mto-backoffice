package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.production.DailyReportClient;
import com.alejandro.mtobackoffice.client.production.ProductionCatalogClient;
import com.alejandro.mtobackoffice.client.production.ProgressClient;
import com.alejandro.mtobackoffice.client.production.WireRunClient;
import org.springframework.stereotype.Component;

/**
 * Los clientes que usan las pantallas de produccion, juntos, como {@code ResourcesClients}. Los de
 * mto-configuration son para nombrar lo que mto-production solo guarda como id ({@link ProductionNames}).
 */
@Component
public record ProductionClients(ProgressClient progress, DailyReportClient reports, WireRunClient wireRuns, ProductionCatalogClient catalog,
                                ExecutionPackageClient packages, StationClient stations, TrackClient tracks, BusinessEntityClient companies) {
}
