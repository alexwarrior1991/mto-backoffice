package com.alejandro.mtobackoffice.client.dto;

import java.time.LocalDate;

/** De que se pide el panel: todo, un paquete o una via, y de que dias, los dos incluidos. Sin dias, el servicio pone los suyos. */
public record DashboardQuery(Long executionPackageId, Long trackId, LocalDate from, LocalDate to) {
}
