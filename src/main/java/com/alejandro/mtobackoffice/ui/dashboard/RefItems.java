package com.alejandro.mtobackoffice.ui.dashboard;

import com.alejandro.mtobackoffice.ui.master.RefItem;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/** Las opciones de un desplegable con lo que ya esta elegido, aunque no este entre ellas: lo leido se ve siempre. */
public final class RefItems {

    private RefItems() {
    }

    public static List<RefItem> with(List<RefItem> options, RefItem chosen) {
        return with(options, chosen == null ? List.of() : List.of(chosen));
    }

    public static List<RefItem> with(List<RefItem> options, Collection<RefItem> chosen) {
        return Stream.concat(options.stream(), chosen.stream()).filter(Objects::nonNull).distinct().toList();
    }
}
