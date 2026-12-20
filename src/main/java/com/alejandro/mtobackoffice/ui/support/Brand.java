package com.alejandro.mtobackoffice.ui.support;

/**
 * La marca de la aplicacion en lo que se dibuja en Java (el esquema de una via, el mapa de produccion):
 * un SVG volcado tal cual no hereda la letra de la hoja de estilo cuando la nombra el mismo. El resto lo
 * pone {@code styles.css}. mto-frontend lleva lo mismo en {@code src/ui/brand.js}.
 */
public final class Brand {

    /**
     * JetBrains Mono, servida por la propia aplicacion ({@code styles.css}), y detras las
     * monoespaciadas del sistema por si no llegara. Con comillas simples: va dentro de un atributo del SVG.
     */
    public static final String FONT_FAMILY =
            "'JetBrains Mono Variable', 'JetBrains Mono', ui-monospace, SFMono-Regular, Menlo, Consolas, monospace";

    private Brand() {
    }
}
