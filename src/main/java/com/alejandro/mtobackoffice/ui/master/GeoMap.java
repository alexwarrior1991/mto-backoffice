package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.dto.master.TracksMapDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.DomEvent;
import com.vaadin.flow.component.EventData;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.shared.Registration;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * El mapa cartografico de la catenaria: el elemento {@code <mto-geo-map>} ({@code frontend/geomap/mto-geo-map.js}),
 * que envuelve el nucleo de dibujo de mto-frontend sobre Leaflet ({@code geoMapModel.js}, {@code geoMapLeaflet.js},
 * {@code geoMapMaintenance.js} y {@code geoMap.css}, copiados tal cual: un cambio se hace en los dos repositorios).
 * Leaflet (BSD-2-Clause) se
 * usa directamente; nada de Vaadin Maps, que es de pago.
 *
 * <p>El servidor le da, como propiedades, la respuesta de {@code GET /tracks/map} tal cual y sus opciones
 * ({@link Options}), y con una llamada por via, su mapa de produccion cuando se colorea por avance
 * ({@link #setTrackProgress}). El modelo de dibujo se construye en el navegador. Aqui no se dibuja ni se calcula
 * nada. Lo que el servidor hace sobre el mapa ({@link #fitAll}, {@link #fitTrack}, {@link #openPole}) son llamadas
 * a funciones del elemento, y lo que el mapa le dice, eventos del DOM ({@link OpenSheetEvent},
 * {@link OpenProductionMapEvent}, {@link FollowLinkEvent}). El mantenimiento se pinta encima con
 * {@link #setMaintenance}.</p>
 *
 * <p>El elemento es una region con nombre, que es lo que encuentra un lector de pantalla (y el e2e).</p>
 */
@Tag("mto-geo-map")
@NpmPackage(value = "leaflet", version = "1.9.4")
@JsModule("./geomap/mto-geo-map.js")
@CssImport("leaflet/dist/leaflet.css")
@CssImport("./geomap/geoMap.css")
public class GeoMap extends Component {

    public static final String LABEL = "Mapa de la catenaria";
    public static final String COLOR_BY_TRACK = "track";
    public static final String COLOR_BY_PROGRESS = "progress";
    public static final String PROGRESS_LOADING = "loading";
    public static final String PROGRESS_READY = "ready";
    public static final String PROGRESS_ERROR = "error";

    /** Lo que no viene no viaja: para el nucleo, una clave ausente y una nula son lo mismo. */
    private static final JsonMapper JSON = JsonMapper.builder()
            .changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(JsonInclude.Include.NON_NULL)).build();

    /** Las teselas de fondo; sin {@code url}, fondo liso. */
    public record Tiles(String url, String attribution) {
    }

    /** Un estado de obra: su nombre y su color; {@code border}, solo en «sin datos». */
    public record State(String label, String color, String border) {

        public State(String label, String color) {
            this(label, color, null);
        }
    }

    /**
     * Lo que el elemento necesita ademas de la respuesta.
     *
     * @param colorBy           {@link #COLOR_BY_TRACK} o {@link #COLOR_BY_PROGRESS}
     * @param fitKey            la seleccion: cuando cambia, el mapa se vuelve a encuadrar
     * @param texts             los textos del mapa, sin tildes como el resto de esta aplicacion
     * @param states            por estado de mto-production, su nombre y su color, en el orden de la leyenda
     * @param noState           lo que no casa con produccion o no tiene estado
     * @param kpTexts           cada KP de la respuesta dicho en km+m
     * @param kindLabels        el nombre de cada tipo de acceso a via
     * @param productionMapPath la ruta del mapa de produccion; nula si no se ofrece
     */
    public record Options(String colorBy, String fitKey, Tiles tiles, Map<String, String> texts, Map<String, State> states, State noState,
                          Map<String, String> kpTexts, Map<String, String> kindLabels, String productionMapPath) {
    }

    /** El mapa de produccion de una via, con lo justo para colorearla: sus postes, sus vanos y su avance. */
    public record Progress(String status, ProductionMap map) {

        public static final Progress LOADING = new Progress(PROGRESS_LOADING, null);
        public static final Progress ERROR = new Progress(PROGRESS_ERROR, null);

        public static Progress ready(ProductionMap map) {
            return new Progress(PROGRESS_READY, map);
        }
    }

    public record ProductionMap(BigDecimal ratio, List<ProductionPole> poles, List<ProductionSpan> spans) {
    }

    public record ProductionPole(String code, BigDecimal kp, String state) {
    }

    public record ProductionSpan(int index, String state) {
    }

    /** «Ficha» en el popup de un poste: el id del perfil. */
    @DomEvent("open-sheet")
    public static class OpenSheetEvent extends ComponentEvent<GeoMap> {

        private final Long profileId;

        public OpenSheetEvent(GeoMap source, boolean fromClient, @EventData("event.detail.poleId") String poleId) {
            super(source, fromClient);
            this.profileId = idOf(poleId);
        }

        /** El perfil del poste; nulo si lo que llego no es un id. */
        public Long profileId() {
            return profileId;
        }
    }

    /** «Mapa de produccion» en el popup de un poste: su via y su paquete. */
    @DomEvent("open-production-map")
    public static class OpenProductionMapEvent extends ComponentEvent<GeoMap> {

        private final Long trackId;
        private final Long executionPackageId;

        public OpenProductionMapEvent(GeoMap source, boolean fromClient, @EventData("event.detail.trackId") String trackId,
                                      @EventData("event.detail.executionPackageId") String executionPackageId) {
            super(source, fromClient);
            this.trackId = idOf(trackId);
            this.executionPackageId = idOf(executionPackageId);
        }

        public Long trackId() {
            return trackId;
        }

        public Long executionPackageId() {
            return executionPackageId;
        }
    }

    /** Un enlace del popup de un defecto: la ruta de su ficha en esta aplicacion. */
    @DomEvent("follow-link")
    public static class FollowLinkEvent extends ComponentEvent<GeoMap> {

        private final String href;

        public FollowLinkEvent(GeoMap source, boolean fromClient, @EventData("event.detail.href") String href) {
            super(source, fromClient);
            this.href = href;
        }

        public String href() {
            return href;
        }
    }

    private TracksMapDto response;
    private Options options;
    private GeoMapMaintenance maintenance;
    private boolean showAccessPoints = true;
    private final Map<Long, Progress> progress = new LinkedHashMap<>();

    public GeoMap() {
        getElement().setAttribute("role", "region");
        getElement().setAttribute("aria-label", LABEL);
        getElement().getClassList().add("mto-geomap-frame");
        getElement().setProperty("showAccessPoints", true);
    }

    /** Lo que respondio {@code GET /tracks/map}, tal cual: el modelo de dibujo lo saca de ahi el navegador. */
    public void setResponse(TracksMapDto response) {
        this.response = response;
        getElement().setPropertyJson("response", JSON.valueToTree(response));
    }

    public void setOptions(Options options) {
        this.options = options;
        getElement().setPropertyJson("options", JSON.valueToTree(options));
    }

    /** Pinta el mantenimiento encima: la revision de cada poste, los equipos y los defectos. */
    public void setMaintenance(GeoMapMaintenance maintenance) {
        this.maintenance = maintenance;
        getElement().setPropertyJson("maintenance", JSON.valueToTree(maintenance));
    }

    /** Quita o pone los accesos a via, sin volver a pintar lo demas. */
    public void setShowAccessPoints(boolean visible) {
        this.showAccessPoints = visible;
        getElement().setProperty("showAccessPoints", visible);
    }

    /**
     * El mapa de produccion de una via, cuando llega (o que se esta pidiendo, o que fallo). Va en una llamada por
     * via y no en una propiedad con todas, que viajaria entera con cada una que llega.
     */
    public void setTrackProgress(Long trackId, Progress entry) {
        progress.put(trackId, entry);
        getElement().callJsFunction("trackProgress", String.valueOf(trackId), (ObjectNode) JSON.valueToTree(entry));
    }

    /** Olvida los mapas de produccion: todas las vias vuelven a «cargando». */
    public void clearProgress() {
        progress.clear();
        getElement().callJsFunction("clearProgress");
    }

    /** Encuadra todos los postes. */
    public void fitAll() {
        getElement().callJsFunction("fitAll");
    }

    /** Encuadra una via. */
    public void fitTrack(Long trackId) {
        getElement().callJsFunction("fitTrack", String.valueOf(trackId));
    }

    /** Lleva el mapa a un poste y abre su popup, con el foco en «Ficha». */
    public void openPole(Long profileId) {
        getElement().callJsFunction("openPole", String.valueOf(profileId));
    }

    public Registration addOpenSheetListener(ComponentEventListener<OpenSheetEvent> listener) {
        return addListener(OpenSheetEvent.class, listener);
    }

    public Registration addOpenProductionMapListener(ComponentEventListener<OpenProductionMapEvent> listener) {
        return addListener(OpenProductionMapEvent.class, listener);
    }

    public Registration addFollowLinkListener(ComponentEventListener<FollowLinkEvent> listener) {
        return addListener(FollowLinkEvent.class, listener);
    }

    /**
     * Las propiedades vuelven solas al elemento si se vuelve a poner en la pagina; lo que se le dijo con una
     * llamada, no: se repite.
     */
    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (!attachEvent.isInitialAttach()) {
            progress.forEach((trackId, entry) -> getElement().callJsFunction("trackProgress", String.valueOf(trackId),
                    (ObjectNode) JSON.valueToTree(entry)));
        }
    }

    /** Para los tests: lo que se le ha pasado. */
    public TracksMapDto response() {
        return response;
    }

    public Options options() {
        return options;
    }

    public GeoMapMaintenance maintenance() {
        return maintenance;
    }

    public boolean showsAccessPoints() {
        return showAccessPoints;
    }

    public Map<Long, Progress> progress() {
        return Map.copyOf(progress);
    }

    /** La respuesta tal como viaja al elemento. */
    public String responseJson() {
        return String.valueOf(getElement().getPropertyRaw("response"));
    }

    private static Long idOf(String value) {
        return value != null && value.matches("\\d{1,18}") ? Long.valueOf(value) : null;
    }
}
