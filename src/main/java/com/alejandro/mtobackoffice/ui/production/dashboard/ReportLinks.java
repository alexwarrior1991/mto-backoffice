package com.alejandro.mtobackoffice.ui.production.dashboard;

import com.alejandro.mtobackoffice.client.dto.DashboardQuery;
import com.alejandro.mtobackoffice.client.dto.production.ReportStatus;
import com.alejandro.mtobackoffice.ui.production.DailyReportsView;
import com.vaadin.flow.router.RouterLink;

/** Los enlaces del panel a la lista de partes, con lo mismo que se mira. */
record ReportLinks(DashboardQuery query) {

    /** La lista no sabe de vias: mirando una, no se enlaza, porque ensenaria otros partes. */
    boolean available() {
        return query.trackId() == null;
    }

    RouterLink to(String text, ReportStatus status) {
        RouterLink link = new RouterLink(text, DailyReportsView.class);
        link.setQueryParameters(DailyReportsView.query(query.executionPackageId(), status, query.from(), query.to()));
        return link;
    }
}
