package com.alejandro.mtobackoffice.client.dto.stock;

import com.alejandro.mtobackoffice.client.dto.AuditDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Una reserva; {@code origin}, de que orden o de que parte viene, o {@code null} (tambien con un mto-stock anterior). */
public record ReservationDto(UUID id, MaterialSummaryDto material, WarehouseSummaryDto warehouse, ProjectSummaryDto project,
                             BigDecimal quantity, ReservationStatus status, Instant reservedAt, Instant releasedAt, Boolean active,
                             AuditDto audit, OriginDto origin) {

    public boolean isActive() {
        return status == ReservationStatus.ACTIVE;
    }
}
