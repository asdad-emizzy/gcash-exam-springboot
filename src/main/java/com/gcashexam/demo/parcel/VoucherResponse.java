package com.gcashexam.demo.parcel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VoucherResponse(String message, VoucherPayload voucher) {
}
