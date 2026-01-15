package com.gcashexam.demo.parcel;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ParcelRequest(
        @NotNull @Positive BigDecimal weightKg,
        @NotNull @Positive BigDecimal heightCm,
        @NotNull @Positive BigDecimal widthCm,
        @NotNull @Positive BigDecimal lengthCm,
        String voucherCode
) {
}
