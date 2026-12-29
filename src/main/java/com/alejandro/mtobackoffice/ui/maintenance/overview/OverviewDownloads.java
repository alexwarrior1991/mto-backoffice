package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.ReportFormat;
import com.alejandro.mtobackoffice.ui.support.Downloads;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.function.Function;

/**
 * Lo que se ve, en PDF para imprimir o en Excel con sus graficas; los dos, en ingles, como los demas informes. Se piden al
 * pulsar, con la consulta con la que se leyo la pantalla.
 */
class OverviewDownloads extends Div {

    private final String idPrefix;
    private final String fileName;

    OverviewDownloads(String idPrefix, String fileName) {
        this.idPrefix = idPrefix;
        this.fileName = fileName;
        addClassName("mto-ov-actions");
        setId(idPrefix + "-downloads");
    }

    /** Lo que se descarga desde ahora: el fichero de esa consulta en cada formato. */
    void offer(Function<ReportFormat, ResponseEntity<byte[]>> file) {
        removeAll();
        for (ReportFormat format : List.of(ReportFormat.PDF, ReportFormat.XLSX)) {
            Anchor link = Downloads.link(idPrefix + "-" + format.parameter(), format.label(), fileName + "." + format.parameter(), () -> file.apply(format));
            link.addClassName("mto-ov-download");
            add(link);
        }
    }
}
