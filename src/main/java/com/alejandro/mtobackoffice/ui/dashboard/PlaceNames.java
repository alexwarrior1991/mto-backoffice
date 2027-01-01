package com.alejandro.mtobackoffice.ui.dashboard;

import com.alejandro.mtobackoffice.ui.master.MasterName;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.master.ReferenceCatalog;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

/**
 * Los paquetes y las vias de un panel: los que se eligen y como se llaman, como {@code placeNames.js} de mto-frontend.
 *
 * <p>mto-maintenance y mto-production guardan los nombres de mto-configuration, pero de lo que ya existia solo los tienen desde
 * que se republican, y mientras tanto los dan nulos. La pantalla puede preguntarlos a su dueno: se completan una vez, al leer la
 * respuesta, y mto-configuration solo se consulta si falta alguno. Lo que tampoco se sabe asi (sin {@code config-read}, o un
 * maestro borrado) se queda nulo, y {@link #packageText} y {@link #trackText} lo dicen con su id.</p>
 */
public final class PlaceNames {

    private final ReferenceCatalog configuration;

    /** @param configuration nulo sin {@code config-read}: no se llama (responderia 403) y los desplegables salen vacios */
    public PlaceNames(ReferenceCatalog configuration) {
        this.configuration = configuration;
    }

    public List<RefItem> packages() {
        return configuration == null ? List.of() : configuration.packages();
    }

    /** Las vias de un paquete, o todas sin el. */
    public List<RefItem> tracks(Long packageId) {
        if (configuration == null) {
            return List.of();
        }
        return packageId == null ? configuration.tracks() : configuration.tracksIn(packageId);
    }

    /** El paquete como opcion de un desplegable: el que no se sabe nombrar, con su id, para que lo elegido se vea. */
    public RefItem packageRef(Long id) {
        return ref(ReferenceCatalog::packageRef, id);
    }

    public RefItem trackRef(Long id) {
        return ref(ReferenceCatalog::trackRef, id);
    }

    /** El nombre que dio el servicio o, si no lo sabe, el de mto-configuration; nulo si tampoco. */
    public String packageName(Long id, String known) {
        return known != null ? known : lookup(ReferenceCatalog::packageNamed, id).map(MasterName::name).orElse(null);
    }

    public String trackName(Long id, String known) {
        return known != null ? known : lookup(ReferenceCatalog::trackNamed, id).map(MasterName::name).orElse(null);
    }

    public static String packageText(Long id, String name) {
        if (name != null) {
            return name;
        }
        return id == null ? "Sin paquete" : "Paquete #" + id;
    }

    public static String trackText(Long id, String name) {
        if (name != null) {
            return name;
        }
        return id == null ? "Sin via" : "Via #" + id;
    }

    /** «EP6 · TRACK 1». */
    public static String trackOfPackage(Long packageId, String packageName, Long trackId, String trackName) {
        return packageText(packageId, packageName) + " · " + trackText(trackId, trackName);
    }

    private RefItem ref(BiFunction<ReferenceCatalog, Long, Optional<RefItem>> reference, Long id) {
        return id == null ? null : lookup(reference, id).orElseGet(() -> new RefItem(id, "#" + id));
    }

    private <T> Optional<T> lookup(BiFunction<ReferenceCatalog, Long, Optional<T>> question, Long id) {
        return id == null || configuration == null ? Optional.empty() : question.apply(configuration, id);
    }
}
