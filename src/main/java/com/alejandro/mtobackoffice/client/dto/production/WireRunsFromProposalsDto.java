package com.alejandro.mtobackoffice.client.dto.production;

import java.util.List;

/**
 * Los cantones dados de alta; los que no, porque traen un aviso; y las vias saltadas, que ya tenian alguno o de las que
 * no sale ninguno.
 */
public record WireRunsFromProposalsDto(List<WireRunDto> created, List<WireRunProposalDto> toReview, List<Long> skipped) {

    public WireRunsFromProposalsDto {
        created = created == null ? List.of() : List.copyOf(created);
        toReview = toReview == null ? List.of() : List.copyOf(toReview);
        skipped = skipped == null ? List.of() : List.copyOf(skipped);
    }
}
