package com.mooc.onlinemooc.dto;

import java.math.BigDecimal;

/**
 * Inbound payload for the share of a sale the platform keeps, in percent. The
 * value is validated by the service: 0 to 100 with at most two decimals.
 */
public record InstructorCommissionUpdateRequest(
        BigDecimal commissionRate) {
}
