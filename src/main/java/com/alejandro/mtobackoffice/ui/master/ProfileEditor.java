package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.configuration.LovResource;
import com.alejandro.mtobackoffice.client.configuration.MasterResource;
import com.alejandro.mtobackoffice.client.dto.master.CantileverDto;
import com.alejandro.mtobackoffice.client.dto.master.LovRef;
import com.alejandro.mtobackoffice.client.dto.master.ProfileDto;
import com.alejandro.mtobackoffice.ui.support.Numbers;
import com.alejandro.mtobackoffice.ui.support.ServerValidation;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Result;
import com.vaadin.flow.data.converter.Converter;
import com.vaadin.flow.data.validator.RegexpValidator;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Alta o modificacion de un perfil: identificador, KP, via, medidas y las referencias a catalogo
 * (una por campo salvo seccionamientos, anclajes y aparatos de seccionamiento, que son varios),
 * sus mensulas (hasta tres, cada una con su brazo de atirantado) y, de solo lectura, los
 * seccionadores que cuelgan de el (un poste admite varios).
 *
 * <p>Las mensulas siguen la regla de las colecciones de hijos (README_API.md §4): si nadie las
 * toca van a {@code null} y el servicio las deja como estan; si alguien las toca, va la lista
 * entera. Los seccionadores no se cambian desde aqui: el vinculo es de cada uno ({@code profileId}) y
 * se cambia en su editor, y el servicio ignora los que llegan dentro del perfil
 * (mto-configuration#31). Viajan como se leyeron, en la copia de la fila.</p>
 *
 * <p>Las coordenadas del poste (latitud y longitud, WGS 84) son opcionales, las dos o ninguna, con las mismas
 * comprobaciones y los mismos mensajes que las de un punto de acceso a la via ({@link TrackAccessPointEditor}):
 * con ellas el poste sale en el mapa ({@code infraestructura/mapa}).</p>
 */
public class ProfileEditor extends MasterEditorDialog<ProfileDto> {

    static final int PROFILE_ID_MAX_LENGTH = 50;
    /**
     * El KP del perfil, y el propio de un seccionador sin poste: metros con punto decimal y con
     * signo, como en mto-configuration ({@code KpText}): un poste de antes del origen de la
     * kilometracion va en negativo ({@code -77.960}).
     */
    static final String KP_PATTERN = "-?\\d+(\\.\\d+)?";
    /** El signo, 9 enteros, el punto y 3 decimales: {@code -999999999.999}. */
    static final int KP_MAX_LENGTH = 14;
    static final String KP_TOO_LONG = "Como mucho " + KP_MAX_LENGTH + " caracteres";
    /** El tope del servicio ({@code PROFILE_MAX_CANTILEVERS}); el boton de anadir se apaga al llegar. */
    static final int MAX_CANTILEVERS = 3;

    private final ChildrenEditor<CantileverDto> cantilevers;

    /** Una referencia vaciada: sin id ni codigo, viaja como {@code {}} (LovRef no manda lo nulo). */
    static final LovRef CLEARED = new LovRef(null, null, null);

    private final List<LovRef> optionalRefsRead;

    public ProfileEditor(ProfileDto dto, ReferenceCatalog catalog, LovCatalog lovs,
                         Function<ProfileDto, ProfileDto> saver, Consumer<ProfileDto> onSaved) {
        super(MasterResource.PROFILES, ProfileDto.class, dto, saver, onSaved);
        // Las referencias opcionales tal como llegaron: vaciar una que tenia valor viaja como {}.
        optionalRefsRead = optionalRefs(dto);

        TextField profileId = text("Identificador", PROFILE_ID_MAX_LENGTH, true);
        // Sin maximo en el campo: el navegador cortaria lo escrito a 14, espacios incluidos, y se guardaria
        // otro KP. La longitud se comprueba despues de recortar, y lo que no cabe es un error.
        TextField kp = new TextField("KP");
        kp.setRequiredIndicatorVisible(true);
        kp.setHelperText("Metros, con punto decimal: 10.500 (antes del origen, -77.960)");
        ComboBox<RefItem> track = Pickers.reference("Via", catalog.tracks());
        track.setRequiredIndicatorVisible(true);
        IntegerField orderInTrack = new IntegerField("Orden en la via");
        orderInTrack.setReadOnly(true);
        orderInTrack.setHelperText("Lo fija la importacion del maestro");
        ComboBox<LovRef> profileStatus = Pickers.lov("Estado", lovs.of(LovResource.PROFILE_STATUSES));
        profileStatus.setRequiredIndicatorVisible(true);
        ComboBox<LovRef> poleType = Pickers.lov("Tipo de poste", lovs.of(LovResource.POLE_TYPES));
        ComboBox<LovRef> foundation = Pickers.lov("Cimentacion", lovs.of(LovResource.FOUNDATIONS));
        ComboBox<LovRef> anchorageFoundation = Pickers.lov("Cimentacion de anclaje", lovs.of(LovResource.ANCHORAGE_FOUNDATIONS));
        ComboBox<LovRef> portal = Pickers.lov("Portico", lovs.of(LovResource.PORTALS));
        ComboBox<LovRef> returnSupport = Pickers.lov("Soporte de retorno", lovs.of(LovResource.RETURN_SUPPORTS));
        ComboBox<LovRef> supportType = Pickers.lov("Tipo de soporte", lovs.of(LovResource.SUPPORT_TYPES));
        ComboBox<LovRef> assemblyConfiguration = Pickers.lov("Configuracion de montaje", lovs.of(LovResource.ASSEMBLY_CONFIGURATIONS));
        MultiSelectComboBox<LovRef> sectionings = Pickers.lovs("Seccionamientos", lovs.of(LovResource.SECTIONINGS));
        MultiSelectComboBox<LovRef> anchorages = Pickers.lovs("Anclajes", lovs.of(LovResource.ANCHORAGES));
        MultiSelectComboBox<LovRef> sectioningFeedings = Pickers.lovs("Aparatos de seccionamiento y alimentacion", lovs.of(LovResource.DISCONNECTOR_FUNCTIONS));
        BigDecimalField span = new BigDecimalField("Vano hasta el siguiente (m)");
        BigDecimalField heightCantileverSupport = new BigDecimalField("Altura del soporte de mensula (mm)");
        BigDecimalField poleGaugeLocation = new BigDecimalField("Distancia del eje de la via al poste (mm)");
        BigDecimalField railPoleDistance = new BigDecimalField("Desnivel del carril a la base del soporte (mm, con signo)");
        BigDecimalField latitude = new BigDecimalField("Latitud");
        latitude.setId("profile-latitude");
        latitude.setHelperText("Grados decimales (WGS 84)");
        BigDecimalField longitude = new BigDecimalField("Longitud");
        longitude.setId("profile-longitude");
        longitude.setHelperText("Grados decimales (WGS 84)");

        binder.forField(profileId).asRequired("El identificador es obligatorio").bind("profileId");
        // Recortado antes de comprobarlo y de enviarlo, como en mto-frontend.
        binder.forField(kp).asRequired("El KP es obligatorio")
                .withConverter(Converter.<String, String>from(text -> Result.ok(text == null ? null : text.trim()), value -> value == null ? "" : value))
                .withValidator(text -> text.length() <= KP_MAX_LENGTH, KP_TOO_LONG)
                .withValidator(new RegexpValidator("Numero con punto decimal, como 10.500", KP_PATTERN)).bind("kp");
        binder.forField(track).asRequired("La via es obligatoria").withConverter(Pickers.refToId(catalog::trackRef)).bind("trackId");
        binder.forField(orderInTrack).bind("orderInTrack");
        binder.forField(profileStatus).asRequired("El estado es obligatorio").bind("profileStatus");
        binder.forField(poleType).bind("poleType");
        binder.forField(foundation).bind("foundation");
        binder.forField(anchorageFoundation).bind("anchorageFoundation");
        binder.forField(portal).bind("portal");
        binder.forField(returnSupport).bind("returnSupport");
        binder.forField(supportType).bind("supportType");
        binder.forField(assemblyConfiguration).bind("assemblyConfiguration");
        binder.forField(sectionings).withConverter(Pickers.lovSetToList()).bind("sectionings");
        binder.forField(anchorages).withConverter(Pickers.lovSetToList()).bind("anchorages");
        binder.forField(sectioningFeedings).withConverter(Pickers.lovSetToList()).bind("sectioningFeedings");
        // Las columnas de README_API.md §4 bis: el vano no es negativo, las tres en mm son enteras y
        // solo el desnivel del carril a la base del soporte lleva signo (negativo con la base por encima,
        // un soporte de tunel). Los limites de cifras los dice el servicio.
        binder.forField(span).withValidator(Numbers.nonNegative()).bind("span");
        binder.forField(heightCantileverSupport).withValidator(Numbers.whole(false)).bind("heightCantileverSupport");
        binder.forField(poleGaugeLocation).withValidator(Numbers.whole(false)).bind("poleGaugeLocation");
        binder.forField(railPoleDistance).withValidator(Numbers.whole(true)).bind("railPoleDistance");
        // Las dos o ninguna: la que falta es la que se marca, como el 400 del servicio.
        binder.forField(latitude).withValidator(Numbers.coordinate(90))
                .withValidator(value -> value != null || longitude.getValue() == null, TrackAccessPointEditor.LATITUDE_MISSING).bind("latitude");
        binder.forField(longitude).withValidator(Numbers.coordinate(180))
                .withValidator(value -> value != null || latitude.getValue() == null, TrackAccessPointEditor.LONGITUDE_MISSING).bind("longitude");

        // Los seccionadores se ensenan, pero no pasan por el Binder ni se cambian aqui: ver la clase.
        TextField disconnectors = new TextField("Seccionadores");
        disconnectors.setId("profile-disconnectors");
        disconnectors.setReadOnly(true);
        disconnectors.setValue(disconnectorsText(dto));
        disconnectors.setHelperText("Los que cuelgan de este perfil. Cada uno se vincula desde Seccionadores, en su editor.");

        cantilevers = new ChildrenEditor<>("Mensulas", "cantilevers", dto.getCantilevers(), MAX_CANTILEVERS, CantileverDto::new,
                (child, accepted) -> new CantileverDialog(child, lovs, accepted).open(), grid -> {
                    grid.addColumn(child -> child.getCantileverType() == null ? "" : child.getCantileverType().label()).setHeader("Tipo").setAutoWidth(true).setFlexGrow(1);
                    grid.addColumn(CantileverDto::getCwHeight).setHeader("Altura del hilo (m)").setAutoWidth(true);
                    grid.addColumn(CantileverDto::getStagger).setHeader("Descentramiento (cm)").setAutoWidth(true);
                    grid.addColumn(CantileverDto::getCatenaryHeight).setHeader("Altura del sistema (m)").setAutoWidth(true);
                    grid.addColumn(ProfileEditor::armOf).setHeader("Brazo de atirantado").setAutoWidth(true);
                });

        form.add(profileId, kp, track, orderInTrack, profileStatus, poleType, foundation, anchorageFoundation,
                portal, returnSupport, supportType, assemblyConfiguration, sectionings, anchorages, sectioningFeedings,
                span, heightCantileverSupport, poleGaugeLocation, railPoleDistance, latitude, longitude, disconnectors, cantilevers);
        wide(sectionings);
        wide(anchorages);
        wide(sectioningFeedings);
        wide(disconnectors);
        wide(cantilevers);
        ready();
    }

    /** Los seccionadores del poste por nombre, como los manda el servicio, o «Ninguno». */
    public static String disconnectorsText(ProfileDto dto) {
        List<String> labels = dto.disconnectorsOnThePole().stream().map(one -> Pickers.disconnectorRef(one).label()).toList();
        return labels.isEmpty() ? "Ninguno" : String.join(", ", labels);
    }

    private static String armOf(CantileverDto child) {
        if (child.getSteadyArm() == null) {
            return "Sin brazo";
        }
        String type = child.getSteadyArm().getSteadyArmType() == null ? "" : child.getSteadyArm().getSteadyArmType().label();
        String length = child.getSteadyArm().getLength() == null ? "" : " " + child.getSteadyArm().getLength() + " mm";
        return (type + length).trim();
    }

    /**
     * Las ménsulas van enteras si se tocaron. Y una referencia opcional que tenia valor y se ha
     * vaciado viaja como {@code {}}: para el servicio {@code null} es «no la toques» (README_API.md §4
     * de mto-configuration) y la referencia se quedaba como estaba, aunque la pantalla la ensenara
     * vacia. Igual que en mto-frontend ({@code CLEARED_LOV_REF}).
     */
    @Override
    protected void prepare(ProfileDto dto) {
        cantilevers.edited().ifPresent(dto::setCantilevers);
        List<LovRef> now = optionalRefs(dto);
        List<BiConsumer<ProfileDto, LovRef>> setters = List.of(ProfileDto::setPoleType, ProfileDto::setFoundation,
                ProfileDto::setAnchorageFoundation, ProfileDto::setPortal, ProfileDto::setReturnSupport,
                ProfileDto::setSupportType, ProfileDto::setAssemblyConfiguration);
        for (int i = 0; i < setters.size(); i++) {
            if (optionalRefsRead.get(i) != null && now.get(i) == null) {
                setters.get(i).accept(dto, CLEARED);
            }
        }
    }

    @Override
    protected Map<String, Consumer<List<ServerValidation.ChildError>>> childErrors() {
        return Map.of("cantilevers", cantilevers::showErrors);
    }

    /** Las siete referencias opcionales a un catalogo, en el orden de los setters de {@link #prepare}. */
    private static List<LovRef> optionalRefs(ProfileDto dto) {
        return Arrays.asList(dto.getPoleType(), dto.getFoundation(), dto.getAnchorageFoundation(), dto.getPortal(),
                dto.getReturnSupport(), dto.getSupportType(), dto.getAssemblyConfiguration());
    }

    /** Para los tests: las mensulas tal como quedan en el editor. */
    List<CantileverDto> cantilevers() {
        return cantilevers.items();
    }
}
