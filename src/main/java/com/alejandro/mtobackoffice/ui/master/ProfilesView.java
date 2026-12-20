package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.LovClient;
import com.alejandro.mtobackoffice.client.configuration.LovResource;
import com.alejandro.mtobackoffice.client.configuration.MasterResource;
import com.alejandro.mtobackoffice.client.configuration.ProfileClient;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.dto.master.CantileverDto;
import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.master.LovRef;
import com.alejandro.mtobackoffice.client.dto.master.ProfileDto;
import com.alejandro.mtobackoffice.configuration.security.SecurityRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Los perfiles (postes): el maestro grande, miles de filas, asi que la lista se pagina en el servidor. Se eligen arriba,
 * todo en el servicio, por «Paquete» ({@code executionPackageId}, el de su via), «Via» ({@code trackId}: con un paquete
 * elegido, entre las suyas, y cambiar de paquete la conserva si el nuevo la tiene y la vacia si no, con una sola
 * peticion) y «Estado», ademas del texto. Sin orden elegido salen en el orden fisico de cada via, el del servicio
 * ({@code orderInTrack}, {@code kp}, {@code id}).
 *
 * <p>Cada fila dice lo principal: identificador, KP en km+m («17+525», {@link KpFormat}; tambien en el nombre de un
 * perfil), via, tipo de poste, los tipos de sus mensulas, sus seccionamientos, el vano y el estado, y ofrece a quien
 * solo lee tambien «Ficha» ({@code sheet-<id>}), la ficha del perfil con su dibujo y sus vecinos en la via
 * ({@link ProfileSheetDialog}). Como en mto-frontend.</p>
 */
@Route(value = MasterView.ROUTE_PREFIX + "/perfiles", layout = MainLayout.class)
@PageTitle("Perfiles")
@Menu(title = "Perfiles", order = 13, icon = "vaadin:map-marker")
@RolesAllowed(SecurityRoles.CONFIG_READ)
public class ProfilesView extends MasterView<ProfileDto> {

    private final ProfileClient profiles;
    private final ReferenceCatalog catalog;
    private final LovCatalog lovs;
    private final ComboBox<RefItem> executionPackage;
    private final ComboBox<RefItem> track;
    private final ComboBox<LovRef> status = new ComboBox<>("Estado");
    /** Mientras el paquete recoloca la via: una sola peticion por cambio, la del paquete. */
    private boolean narrowing;

    public ProfilesView(ProfileClient client, TrackClient tracks, ExecutionPackageClient packages, StationClient stations,
                        BusinessEntityClient companies, LovClient lovClient,
                        AuthenticationContext authentication, ObjectMapper objectMapper) {
        super(MasterResource.PROFILES, ProfileDto.class, client, authentication, objectMapper);
        this.profiles = client;
        this.catalog = new ReferenceCatalog(packages, stations, tracks, companies);
        this.lovs = new LovCatalog(lovClient);
        executionPackage = Pickers.reference("Paquete", catalog.packages());
        executionPackage.setId("profiles-package");
        track = Pickers.reference("Via", catalog.tracks());
        track.setId("profiles-track");
        status.setId("profiles-status");
        executionPackage.addValueChangeListener(change -> {
            narrowTracks(change.getValue());
            refresh();
        });
        track.addValueChangeListener(change -> {
            if (!narrowing) {
                refresh();
            }
        });
        status.setItems(lovs.of(LovResource.PROFILE_STATUSES));
        status.setItemLabelGenerator(LovRef::label);
        status.setClearButtonVisible(true);
        status.addValueChangeListener(change -> refresh());
        init();
    }

    /**
     * Las vias que ofrece «Via»: las del paquete elegido, o todas sin paquete. La elegida se queda si el paquete nuevo la
     * tiene; si no, se vacia, para que nunca viaje una via que el desplegable no ofrece.
     */
    private void narrowTracks(RefItem pkg) {
        List<RefItem> offered = pkg == null ? catalog.tracks() : catalog.tracksIn(pkg.id());
        RefItem chosen = track.getValue();
        narrowing = true;
        try {
            track.setItems(offered);
            track.setValue(chosen != null && offered.contains(chosen) ? chosen : null);
        } finally {
            narrowing = false;
        }
    }

    @Override
    protected List<Component> extraFilters() {
        return List.of(executionPackage, track, status);
    }

    @Override
    protected void addFilters(Map<String, Object> filter) {
        if (executionPackage.getValue() != null) {
            filter.put("executionPackageId", executionPackage.getValue().id());
        }
        if (track.getValue() != null) {
            filter.put("trackId", track.getValue().id());
        }
        if (status.getValue() != null) {
            filter.put("profileStatusCode", status.getValue().code());
        }
    }

    @Override
    protected void configureColumns(Grid<ProfileDto> grid) {
        grid.addColumn(ProfileDto::getProfileId).setHeader("Identificador").setKey("profileId").setSortProperty("profileId").setSortable(true).setAutoWidth(true);
        grid.addColumn(dto -> KpFormat.format(dto.getKp())).setHeader("KP").setKey("kp").setSortProperty("kp").setSortable(true).setAutoWidth(true);
        grid.addColumn(dto -> catalog.trackName(dto.getTrackId())).setHeader("Via").setKey("track").setSortProperty("track.name").setSortable(true).setFlexGrow(1);
        grid.addColumn(dto -> code(dto.getPoleType())).setHeader("Tipo de poste").setKey("poleType").setSortProperty("poleType.code").setSortable(true).setAutoWidth(true);
        grid.addColumn(ProfilesView::cantileverTypes).setHeader("Mensulas").setKey("cantilevers").setAutoWidth(true);
        grid.addColumn(dto -> ProfileSheetDialog.codes(dto.getSectionings())).setHeader("Seccionamientos").setKey("sectionings").setAutoWidth(true);
        grid.addColumn(dto -> dto.getSpan() == null ? "" : dto.getSpan().stripTrailingZeros().toPlainString()).setHeader("Vano (m)").setKey("span").setAutoWidth(true);
        grid.addColumn(dto -> code(dto.getProfileStatus())).setHeader("Estado").setKey("profileStatus").setSortProperty("profileStatus.code").setSortable(true).setAutoWidth(true);
    }

    /** Los tipos de las mensulas de un perfil, «CT1, CT2»; sin ninguna, la cadena vacia. */
    static String cantileverTypes(ProfileDto dto) {
        return dto.getCantilevers() == null ? "" : ProfileSheetDialog.codes(dto.getCantilevers().stream()
                .map(CantileverDto::getCantileverType).filter(Objects::nonNull).toList());
    }

    /** La ficha se ofrece a quien solo lee tambien: es lectura. */
    @Override
    protected void addRowActions(ProfileDto row, HorizontalLayout actions) {
        actions.add(rowButton("sheet-" + row.getId(), VaadinIcon.FILE_TEXT_O, "Ficha", click -> new ProfileSheetDialog(profiles, catalog, row.getId()).open()));
    }

    private static String code(LovRef ref) {
        return ref == null || ref.code() == null ? "" : ref.code();
    }

    @Override
    protected ProfileDto newDto() {
        return new ProfileDto();
    }

    @Override
    protected MasterEditorDialog<ProfileDto> editor(ProfileDto dto) {
        return new ProfileEditor(dto, catalog, lovs, this::save, this::onSaved);
    }

    @Override
    protected String describe(ProfileDto dto) {
        return MasterHistory.profile(dto, catalog);
    }

    @Override
    protected String deleteConsequences() {
        return " Se borran con el sus mensulas y los brazos de ellas. Si tiene seccionadores en su poste, el servicio no lo borra.";
    }

    @Override
    protected String labelOf(ProfileDto dto) {
        return dto.getProfileId() == null ? super.labelOf(dto) : KpFormat.profileLabel(dto.getProfileId(), dto.getKp());
    }
}
