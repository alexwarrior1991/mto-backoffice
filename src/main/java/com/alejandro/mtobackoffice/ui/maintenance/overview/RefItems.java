package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.ui.master.RefItem;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/** Las opciones de un desplegable con lo que ya esta elegido, aunque no este entre ellas: lo leido se ve siempre. */
final class RefItems {

    private RefItems() {
    }

    static List<RefItem> with(List<RefItem> options, RefItem chosen) {
        return with(options, chosen == null ? List.of() : List.of(chosen));
    }

    static List<RefItem> with(List<RefItem> options, Collection<RefItem> chosen) {
        return Stream.concat(options.stream(), chosen.stream()).filter(Objects::nonNull).distinct().toList();
    }
}
