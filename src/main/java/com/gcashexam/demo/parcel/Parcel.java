package com.gcashexam.demo.parcel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Parcel(BigDecimal weightKg, BigDecimal heightCm, BigDecimal widthCm, BigDecimal lengthCm) {
    private static final int SCALE = 2;

    public Parcel {
        weightKg = weightKg.setScale(SCALE, RoundingMode.HALF_UP);
        heightCm = heightCm.setScale(SCALE, RoundingMode.HALF_UP);
        widthCm = widthCm.setScale(SCALE, RoundingMode.HALF_UP);
        lengthCm = lengthCm.setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal volumeCm3() {
        return heightCm.multiply(widthCm).multiply(lengthCm).setScale(SCALE, RoundingMode.HALF_UP);
    }
}
