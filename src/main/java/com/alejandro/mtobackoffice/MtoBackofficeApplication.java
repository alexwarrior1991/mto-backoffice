package com.alejandro.mtobackoffice;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Backoffice web del dominio MTO: un cliente Vaadin de las APIs publicadas por mto-gateway. Sin
 * base de datos, sin broker y sin logica de negocio: lo que la API no da bien se arregla en el
 * servicio, no aqui.
 *
 * <p>{@code @Push} (core, Apache 2.0) permite refrescar la UI desde un hilo de fondo —el progreso
 * de una importacion— sin sondear desde el navegador. Va aqui porque el shell de la aplicacion es
 * el unico sitio donde Vaadin lo admite.</p>
 *
 * <p>El tema tambien se declara aqui. En Vaadin 25 cargarlo es explicito: un shell sin
 * {@code @StyleSheet} (ni {@code @Theme}) deja la aplicacion con la letra y los colores del
 * navegador. {@link Lumo#STYLESHEET} es Lumo, y {@link Lumo#UTILITY_STYLESHEET} las clases de
 * {@code LumoUtility} que usan las vistas, que sin esa hoja no pintan nada.</p>
 *
 * <p>{@link #THEME_STYLESHEET} va detras y solo cambia propiedades de Lumo: el estilo verde y blanco con
 * JetBrains Mono, el mismo que mto-frontend. Sus fuentes, la marca y el favicon se sirven desde la
 * propia aplicacion, en {@code META-INF/resources/assets}: {@code /styles.css} y {@code /assets/**} son
 * rutas que la seguridad de Vaadin deja pasar; cualquier otra ruta estatica es un 403.</p>
 */
@SpringBootApplication
@Push
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet(Lumo.UTILITY_STYLESHEET)
@StyleSheet(MtoBackofficeApplication.THEME_STYLESHEET)
public class MtoBackofficeApplication implements AppShellConfigurator {

    /** El estilo de la aplicacion, sobre Lumo: la letra, el verde, la barra y el menu. */
    public static final String THEME_STYLESHEET = "styles.css";

    /** El favicon: el poste con su catenaria sobre el verde, el de mto-frontend. */
    public static final String FAVICON = "assets/icons/favicon.svg";

    public static void main(String[] args) {
        SpringApplication.run(MtoBackofficeApplication.class, args);
    }

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.addFavIcon("icon", FAVICON, "any");
    }
}
