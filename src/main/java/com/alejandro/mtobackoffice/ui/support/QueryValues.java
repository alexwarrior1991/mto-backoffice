package com.alejandro.mtobackoffice.ui.support;

import com.vaadin.flow.router.QueryParameters;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Lo que se elige en una pantalla, leido de la URL y vuelto a escribir en ella: lo que no se entiende se ignora y lo vacio no
 * viaja. Una lista va junta, {@code trackId=7,8}, como en mto-frontend.
 */
public final class QueryValues {

    /** Un id: hasta 15 cifras, lo que la SPA guarda exacto. */
    private static final Pattern ID = Pattern.compile("\\d{1,15}");
    private static final Pattern METRES = Pattern.compile("-?\\d{1,9}(\\.\\d{1,3})?");
    private static final Pattern CHAINAGE = Pattern.compile("(-?)(\\d+)\\+(\\d{3}(?:\\.\\d+)?)");

    private final QueryParameters parameters;

    public QueryValues(QueryParameters parameters) {
        this.parameters = parameters;
    }

    public Optional<String> text(String name) {
        return parameters.getSingleParameter(name).map(String::trim).filter(value -> !value.isEmpty());
    }

    public Optional<Long> id(String name) {
        return text(name).filter(value -> ID.matcher(value).matches()).map(Long::valueOf);
    }

    public List<Long> ids(String name) {
        return parts(name).stream().filter(value -> ID.matcher(value).matches()).map(Long::valueOf).distinct().toList();
    }

    public Optional<LocalDate> date(String name) {
        try {
            return text(name).map(LocalDate::parse);
        } catch (DateTimeParseException notADay) {
            return Optional.empty();
        }
    }

    public Optional<BigDecimal> kp(String name) {
        return text(name).flatMap(QueryValues::kpOf);
    }

    /** Los valores de un enumerado entre los que se admiten; los demas se ignoran. */
    public <E extends Enum<E>> List<E> values(String name, List<E> admitted) {
        List<String> names = parts(name);
        return admitted.stream().filter(value -> names.contains(value.name())).toList();
    }

    private List<String> parts(String name) {
        return text(name).map(value -> Arrays.stream(value.split(",")).map(String::trim).filter(Predicate.not(String::isEmpty)).toList())
                .orElse(List.of());
    }

    /** Un kp escrito en metros o en km+m, «17+525»; nada si no lo es. */
    public static Optional<BigDecimal> kpOf(String text) {
        String value = text == null ? "" : text.trim().replace(',', '.');
        Matcher chainage = CHAINAGE.matcher(value);
        String metres = chainage.matches() ? chainage.group(1) + chainage.group(2) + chainage.group(3) : value;
        return METRES.matcher(stripZeros(metres)).matches() ? Optional.of(plain(new BigDecimal(metres))) : Optional.empty();
    }

    /** Sin ceros de mas y nunca con exponente: 17100, y no 1.71E+4, que es como viajaria. */
    private static BigDecimal plain(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }

    /** Los ceros de delante de unos km+m, «0+077», no cuentan para lo que cabe. */
    private static String stripZeros(String metres) {
        return metres.replaceFirst("^(-?)0+(?=\\d)", "$1");
    }

    /** La query con lo que se ha elegido, en ese orden; lo nulo y lo vacio no viaja. */
    public static QueryParameters of(Map<String, Object> values) {
        Map<String, String> written = new LinkedHashMap<>();
        values.forEach((name, value) -> {
            String text = write(value);
            if (!text.isEmpty()) {
                written.put(name, text);
            }
        });
        return QueryParameters.simple(written);
    }

    private static String write(Object value) {
        return switch (value) {
            case null -> "";
            case Collection<?> items -> items.stream().map(QueryValues::write).collect(Collectors.joining(","));
            case Enum<?> constant -> constant.name();
            case BigDecimal number -> number.toPlainString();
            default -> value.toString();
        };
    }
}
