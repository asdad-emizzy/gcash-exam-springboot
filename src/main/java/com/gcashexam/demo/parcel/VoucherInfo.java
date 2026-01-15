package com.gcashexam.demo.parcel;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VoucherInfo(
        String code,
        BigDecimal discountRate,
        LocalDate expiry,
        boolean applied
) {
}
