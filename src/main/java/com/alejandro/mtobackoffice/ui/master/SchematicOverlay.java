package com.alejandro.mtobackoffice.ui.master;

import java.util.List;
import java.util.Optional;

/**
 * Lo que otro modulo cuenta encima del esquema de una via ({@link SchematicDrawing}): el dibujo es el mismo, y cada cosa toma
 * su color, se atenua o lleva una marca que se puede pulsar. Lo usa el mapa de mantenimiento, con como va cada activo y que
 * defectos tiene. Como {@code overlay} de {@code SchematicSvg.jsx} en mto-frontend.
 *
 * <p>Lo que se puede pulsar lleva su clave en {@link #PICK_ATTRIBUTE}: quien pone el dibujo en la pagina escucha ahi.</p>
 */
public interface SchematicOverlay {

    /** El atributo con la clave de lo que se puede pulsar. */
    String PICK_ATTRIBUTE = "data-pick";

    /** La clave de lo que se ha pulsado, o de lo que lo lleva dentro, para un oyente del DOM; vacia si no es nada. */
    String PICKED = "(event.target.closest('[" + PICK_ATTRIBUTE + "]')?.dataset.pick ?? '')";

    /** Sin nada encima: el esquema de siempre. */
    SchematicOverlay NONE = (kind, id) -> Optional.empty();

    enum Kind {
        POLE, DISCONNECTOR, INSULATOR
    }

    /** Como se ve algo del esquema, por su id en mto-configuration; vacio si de eso no se dice nada. */
    Optional<Look> look(Kind kind, Long id);

    /** Las marcas de lo que no se dibuja, sobre la via. */
    default List<LoosePin> loosePins() {
        return List.of();
    }

    /** El sitio que se deja, en px y entre los dos lados, al rotulo de cada aislador para su punto y su marca. */
    default int labelRoom() {
        return 0;
    }

    /**
     * Como se ve algo.
     *
     * @param key      lo que se dice al pulsarlo
     * @param faded    si no casa con lo que se busca: se atenua
     * @param selected si es lo que se esta mirando: lleva un cerco
     * @param pin      su marca; nula si no tiene
     */
    record Look(String key, String color, boolean faded, boolean selected, Pin pin) {
    }

    /**
     * Una marca: llena si sigue abierta y hueca si ya se resolvio.
     *
     * @param key   lo que se dice al pulsarla
     * @param ink   el color de su texto cuando va llena
     * @param text  su signo, o cuantas hay
     * @param label lo que dice a quien no la ve, y al pasar por encima
     */
    record Pin(String key, String color, String ink, boolean open, boolean faded, String text, String label) {
    }

    /** Una marca suelta, en un puesto entre los postes dibujados: {@code 2.5}, entre el tercero y el cuarto. */
    record LoosePin(Pin pin, double index) {
    }
}
