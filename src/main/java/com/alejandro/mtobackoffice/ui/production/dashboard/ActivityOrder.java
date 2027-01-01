package com.alejandro.mtobackoffice.ui.production.dashboard;

import com.alejandro.mtobackoffice.client.dto.production.ActivitySituation;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.ActivityProgress;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Que actividades se ensenan primero, como {@code dashboardData.js} de mto-frontend. */
final class ActivityOrder {

    private ActivityOrder() {
    }

    /** Las que van por detras de lo previsto, la peor primero. */
    static List<ActivityProgress> furthestBehind(List<ActivityProgress> activities) {
        return activities.stream().filter(activity -> activity.situation() == ActivitySituation.BEHIND)
                .sorted(Comparator.comparing(activity -> activity.progress().gap())).toList();
    }

    /** Con la que se abre «Hecho cada mes»: la mas atrasada de las que llevan algo con fecha; si no, la primera que lo lleve. */
    static ActivityProgress openingAt(List<ActivityProgress> activities) {
        List<ActivityProgress> dated = activities.stream().filter(ActivityProgress::isDated).toList();
        return Stream.of(furthestBehind(dated), dated, activities).flatMap(List::stream).findFirst().orElseThrow();
    }
}
