package com.gcashexam.demo.parcel;

import java.math.BigDecimal;

public record QuoteResponse(
        String ruleApplied,
        BigDecimal baseCost,
        BigDecimal discountAmount,
        BigDecimal totalCost,
        VoucherInfo voucher
) {
}
