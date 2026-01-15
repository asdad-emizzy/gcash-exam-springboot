package com.gcashexam.demo.parcel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VoucherPayload(
        String code,
        BigDecimal discount,
        LocalDate expiry
) {
}
