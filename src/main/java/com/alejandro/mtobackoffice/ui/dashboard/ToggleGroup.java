package com.alejandro.mtobackoffice.ui.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/** Unas opciones a la vista que se quedan pulsadas: una, como las vistas del mapa, o varias, como lo que se busca en el. */
public class ToggleGroup<E extends Enum<E>> extends Div {

    private final Map<E, NativeButton> buttons = new LinkedHashMap<>();
    private final boolean multiple;
    private final Consumer<List<E>> onChange;
    private Set<E> chosen = Set.of();

    private ToggleGroup(String id, String label, List<E> options, Function<E, String> text, boolean multiple, Consumer<List<E>> onChange) {
        this.multiple = multiple;
        this.onChange = onChange;
        setId(id);
        addClassName("mto-ov-toggles");
        getElement().setAttribute("role", "group");
        getElement().setAttribute("aria-label", label);
        Span name = new Span(label);
        name.addClassName("mto-ov-toggles-label");
        Div row = new Div();
        row.addClassName("mto-ov-toggles-options");
        for (E option : options) {
            NativeButton button = new NativeButton(text.apply(option), click -> choose(option));
            button.setId(id + "-" + option.name());
            button.addClassName("mto-ov-toggle");
            button.getElement().setAttribute("type", "button");
            buttons.put(option, button);
            row.add(button);
        }
        add(name, row);
        show(List.of());
    }

    /** Una de varias: pulsar la elegida no hace nada. */
    public static <E extends Enum<E>> ToggleGroup<E> single(String id, String label, List<E> options, Function<E, String> text, Consumer<E> onChange) {
        return new ToggleGroup<>(id, label, options, text, false, next -> onChange.accept(next.getFirst()));
    }

    /** Ninguna, una o varias, en el orden en que se ofrecen; ninguna es todas. */
    public static <E extends Enum<E>> ToggleGroup<E> multiple(String id, String label, List<E> options, Function<E, String> text, Consumer<List<E>> onChange) {
        return new ToggleGroup<>(id, label, options, text, true, onChange);
    }

    /** Ensena lo elegido sin avisar a nadie. */
    public final void show(Collection<E> values) {
        chosen = Set.copyOf(values);
        buttons.forEach((option, button) -> button.getElement().setAttribute("aria-pressed", String.valueOf(chosen.contains(option))));
    }

    private void choose(E option) {
        if (!multiple) {
            if (!chosen.contains(option)) {
                onChange.accept(List.of(option));
            }
            return;
        }
        Set<E> next = new HashSet<>(chosen);
        if (!next.remove(option)) {
            next.add(option);
        }
        onChange.accept(buttons.keySet().stream().filter(next::contains).toList());
    }
}
