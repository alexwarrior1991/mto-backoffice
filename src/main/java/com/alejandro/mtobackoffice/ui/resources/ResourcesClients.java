package com.alejandro.mtobackoffice.ui.resources;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.resources.AccessPointClient;
import com.alejandro.mtobackoffice.client.resources.InstrumentClient;
import com.alejandro.mtobackoffice.client.resources.OrganizationClient;
import com.alejandro.mtobackoffice.client.resources.ParkingSiteClient;
import com.alejandro.mtobackoffice.client.resources.PersonClient;
import com.alejandro.mtobackoffice.client.resources.QualificationTypeClient;
import com.alejandro.mtobackoffice.client.resources.ResourcesReportClient;
import com.alejandro.mtobackoffice.client.resources.VehicleClient;
import com.alejandro.mtobackoffice.client.resources.VehicleTypeClient;
import com.alejandro.mtobackoffice.client.users.UsersClient;
import org.springframework.stereotype.Component;

/**
 * Los clientes que usan las pantallas de recursos, juntos, como {@code MaintenanceClients}: un solo
 * bean para que las vistas y sus dialogos no carguen una lista de parametros que crece con cada
 * pantalla; cada cliente sigue siendo su propio bean. Los de mto-configuration son para nombrar lo
 * que mto-resources solo guarda como id ({@link ResourcesNames}); los puntos de acceso a la via se piden
 * a mto-resources ({@code accessPoints}), que es quien los aplica a la flota, y {@code reports} da el informe
 * de puestos y perfiles. {@code users} es mto-users: el usuario de una persona se elige entre los suyos, solo
 * con {@code users-read}.
 */
@Component
public record ResourcesClients(PersonClient people, OrganizationClient organization, VehicleTypeClient vehicleTypes,
                               ParkingSiteClient parkingSites, VehicleClient vehicles,
                               QualificationTypeClient qualificationTypes, InstrumentClient instruments, AccessPointClient accessPoints,
                               ResourcesReportClient reports, UsersClient users,
                               ExecutionPackageClient packages,
                               StationClient stations, TrackClient tracks, BusinessEntityClient companies) {
}
