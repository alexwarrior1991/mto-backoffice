package com.alejandro.mtobackoffice.client.dto.master;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Como se dice un KP, que viaja en metros como texto ({@code "17525.000"}): como en el layout, en km+m, «17+525», con
 * los metros con hasta tres decimales y sin ceros de mas («153+948.6»), y con su signo antes de la kilometracion
 * («-0+077.96»). El mismo de {@code formatKp} de mto-frontend.
 */
public final class KpFormat {

    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);

    private KpFormat() {
    }

    /** El KP en km+m; sin KP, la cadena vacia; lo que no es un numero, tal cual (recortado). */
    public static String format(String kp) {
        if (kp == null || kp.isBlank()) {
            return "";
        }
        BigDecimal metres;
        try {
            metres = new BigDecimal(kp.trim());
        } catch (NumberFormatException notANumber) {
            return kp.trim();
        }
        BigDecimal absolute = metres.abs();
        BigDecimal kilometres = absolute.divide(THOUSAND, 0, RoundingMode.DOWN);
        BigDecimal rest = absolute.subtract(kilometres.multiply(THOUSAND)).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros();
        // 999.9996 m redondea a 1000: es el km siguiente.
        if (rest.compareTo(THOUSAND) >= 0) {
            kilometres = kilometres.add(BigDecimal.ONE);
            rest = rest.subtract(THOUSAND);
        }
        String[] parts = rest.toPlainString().split("\\.");
        String whole = "0".repeat(Math.max(0, 3 - parts[0].length())) + parts[0];
        return (metres.signum() < 0 ? "-" : "") + kilometres.toPlainString() + "+" + whole + (parts.length > 1 ? "." + parts[1] : "");
    }

    /** El KP de lo que lo trae como numero (un punto de acceso a la via), en km+m; sin KP, la cadena vacia. */
    public static String format(BigDecimal kp) {
        return kp == null ? "" : format(kp.toPlainString());
    }

    /** Un perfil por su identificador y su KP, «17-1.20 (kp 17+525)»; sin KP, solo el identificador. */
    public static String profileLabel(String code, String kp) {
        String formatted = format(kp);
        return formatted.isEmpty() ? String.valueOf(code) : code + " (kp " + formatted + ")";
    }
}
