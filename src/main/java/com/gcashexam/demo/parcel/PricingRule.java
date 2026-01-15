package com.gcashexam.demo.parcel;

import java.math.BigDecimal;

public interface PricingRule {
    int priority();
    boolean matches(Parcel parcel);
    BigDecimal compute(Parcel parcel);
    String name();
}
