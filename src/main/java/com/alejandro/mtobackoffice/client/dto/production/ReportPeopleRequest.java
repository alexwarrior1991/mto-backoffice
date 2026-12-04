package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Quien trabajo en un parte, la lista entera: la que llega sustituye a la anterior. */
public record ReportPeopleRequest(List<PersonHours> people) {

    public record PersonHours(UUID personId, BigDecimal hours) {
    }
}
