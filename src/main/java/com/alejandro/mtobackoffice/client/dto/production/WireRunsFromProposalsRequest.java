package com.alejandro.mtobackoffice.client.dto.production;

import java.util.List;

/** Las vias de las que se dan de alta, de una vez, los cantones que propone el servicio (catenaria flexible). */
public record WireRunsFromProposalsRequest(List<Long> trackIds) {
}
