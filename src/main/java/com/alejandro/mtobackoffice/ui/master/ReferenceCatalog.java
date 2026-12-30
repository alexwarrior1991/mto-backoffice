package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.MasterClient;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.dto.master.BusinessEntityDto;
import com.alejandro.mtobackoffice.client.dto.master.MasterDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.UiErrors;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Los nombres de los maestros a los que apuntan los ids de una fila ({@code executionPackageId},
 * {@code stationId}, {@code trackId}, {@code companyId}): el servicio devuelve ids, y una persona
 * quiere leer nombres y elegir de un desplegable.
 *
 * <p>Se carga perezosamente y una sola vez por pantalla: paquetes, estaciones y vias son pocos
 * cientos de filas y desde que las listas van sin hijos pesan poco. Los perfiles no estan aqui
 * (son miles): quien tenga que elegir uno lo busca en el servidor ({@link Pickers#lazyProfile}).</p>
 */
public final class ReferenceCatalog {

    /** Mas que cualquiera de estos maestros; por debajo del tope de Spring Data. */
    static final int ALL = 1000;

    private final ExecutionPackageClient packages;
    private final StationClient stations;
    private final TrackClient tracks;
    private final BusinessEntityClient companies;

    private List<RefItem> packageItems;
    private List<Located> stationRows;
    private List<Located> trackRows;
    private List<RefItem> companyItems;

    /** Una estacion o una via leida: como opcion de un desplegable, como se llama a secas y de que paquete es. */
    private record Located(RefItem item, MasterName name, Long packageId) {
    }

    public ReferenceCatalog(ExecutionPackageClient packages, StationClient stations, TrackClient tracks, BusinessEntityClient companies) {
        this.packages = packages;
        this.stations = stations;
        this.tracks = tracks;
        this.companies = companies;
    }

    public List<RefItem> packages() {
        if (packageItems == null) {
            packageItems = load(packages, dto -> new RefItem(dto.getId(), dto.getName()));
        }
        return packageItems;
    }

    public List<RefItem> stations() {
        return stationRows().stream().map(Located::item).toList();
    }

    public List<RefItem> tracks() {
        return trackRows().stream().map(Located::item).toList();
    }

    /** Las estaciones de un paquete: una orden de mantenimiento es de un solo EP, y solo se le ofrece lo suyo. */
    public List<RefItem> stationsIn(Long packageId) {
        return itemsIn(stationRows(), packageId);
    }

    /** Las vias de un paquete, como {@link #stationsIn}. */
    public List<RefItem> tracksIn(Long packageId) {
        return itemsIn(trackRows(), packageId);
    }

    public List<RefItem> companies() {
        if (companyItems == null) {
            try {
                companyItems = companies.findAll().stream().map(dto -> new RefItem(dto.id(), dto.label())).toList();
            } catch (BackofficeApiException failure) {
                UiErrors.show(failure);
                companyItems = List.of();
            }
        }
        return companyItems;
    }

    public String packageName(Long id) {
        return packageRef(id).map(RefItem::label).orElseGet(() -> idOf(id));
    }

    public String stationName(Long id) {
        return stationRef(id).map(RefItem::label).orElseGet(() -> idOf(id));
    }

    public String trackName(Long id) {
        return trackRef(id).map(RefItem::label).orElseGet(() -> idOf(id));
    }

    public String companyName(Long id) {
        return companyRef(id).map(RefItem::label).orElseGet(() -> idOf(id));
    }

    public Optional<RefItem> packageRef(Long id) {
        return find(packages(), id);
    }

    public Optional<RefItem> stationRef(Long id) {
        return rowOf(stationRows(), id).map(Located::item);
    }

    public Optional<RefItem> trackRef(Long id) {
        return rowOf(trackRows(), id).map(Located::item);
    }

    public Optional<RefItem> companyRef(Long id) {
        return find(companies(), id);
    }

    public Optional<MasterName> packageNamed(Long id) {
        return packageRef(id).map(item -> new MasterName(item.label(), null));
    }

    public Optional<MasterName> stationNamed(Long id) {
        return rowOf(stationRows(), id).map(Located::name);
    }

    public Optional<MasterName> trackNamed(Long id) {
        return rowOf(trackRows(), id).map(Located::name);
    }

    /** Tras un alta o una baja los desplegables tienen que volver a pedirse. */
    public void invalidate() {
        packageItems = null;
        stationRows = null;
        trackRows = null;
        companyItems = null;
    }

    private List<Located> stationRows() {
        if (stationRows == null) {
            stationRows = load(stations, dto -> located(dto.getId(), new MasterName(dto.getName(), dto.getFullName()), dto.getExecutionPackageId()));
        }
        return stationRows;
    }

    private List<Located> trackRows() {
        if (trackRows == null) {
            trackRows = load(tracks, dto -> located(dto.getId(), new MasterName(dto.getName(), null), dto.getExecutionPackageId()));
        }
        return trackRows;
    }

    /** La etiqueta lleva el paquete detras: {@code TRACK 1} existe en varios. */
    private Located located(Long id, MasterName name, Long packageId) {
        return new Located(new RefItem(id, withPackage(name.name(), packageId)), name, packageId);
    }

    private String withPackage(String name, Long packageId) {
        String packageName = packageName(packageId);
        return packageName.isEmpty() ? name : name + " (" + packageName + ")";
    }

    private static Optional<RefItem> find(List<RefItem> items, Long id) {
        return id == null ? Optional.empty() : items.stream().filter(item -> id.equals(item.id())).findFirst();
    }

    private static Optional<Located> rowOf(List<Located> rows, Long id) {
        return id == null ? Optional.empty() : rows.stream().filter(row -> id.equals(row.item().id())).findFirst();
    }

    private static List<RefItem> itemsIn(List<Located> rows, Long packageId) {
        return packageId == null ? List.of() : rows.stream().filter(row -> packageId.equals(row.packageId())).map(Located::item).toList();
    }

    /** Lo que no esta (borrado, o fuera del catalogo cargado) se dice con su id entre almohadillas; sin id, nada. */
    private static String idOf(Long id) {
        return id == null ? "" : "#" + id;
    }

    private <D extends MasterDto, T> List<T> load(MasterClient<D> client, Function<D, T> mapper) {
        try {
            return client.filter(0, ALL, List.of("name,asc"), Map.of()).content().stream().map(mapper).toList();
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            return List.of();
        }
    }

    static String labelOfCompany(BusinessEntityDto dto) {
        return dto.label();
    }
}
