package com.gcashexam.demo.parcel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ParcelQuoteService {
    private static final BigDecimal REJECT_WEIGHT = new BigDecimal("50");
    private static final BigDecimal HEAVY_WEIGHT = new BigDecimal("10");
    private static final BigDecimal SMALL_VOLUME = new BigDecimal("1500");
    private static final BigDecimal MEDIUM_VOLUME = new BigDecimal("2500");
    private static final BigDecimal HEAVY_RATE = new BigDecimal("20");
    private static final BigDecimal SMALL_RATE = new BigDecimal("0.03");
    private static final BigDecimal MEDIUM_RATE = new BigDecimal("0.04");
    private static final BigDecimal LARGE_RATE = new BigDecimal("0.05");
    private static final int MONEY_SCALE = 2;

    private final List<PricingRule> rules;
    private final VoucherClient voucherClient;

    public ParcelQuoteService(VoucherClient voucherClient) {
        this.voucherClient = voucherClient;
        this.rules = List.of(
                heavyRule(),
                smallRule(),
                mediumRule(),
                largeRule()
        ).stream().sorted(Comparator.comparingInt(PricingRule::priority)).toList();
    }

    public QuoteResponse quote(ParcelRequest request) {
        Parcel parcel = new Parcel(request.weightKg(), request.heightCm(), request.widthCm(), request.lengthCm());
        enforceRejectRule(parcel);

        PricingRule matched = rules.stream()
                .filter(rule -> rule.matches(parcel))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No pricing rule matched"));

        BigDecimal baseCost = matched.compute(parcel).setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        Optional<VoucherInfo> voucher = voucherClient.fetch(request.voucherCode());
        BigDecimal discountAmount = voucher
                .filter(VoucherInfo::applied)
                .map(v -> baseCost.multiply(v.discountRate()))
                .orElse(BigDecimal.ZERO)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        BigDecimal total = baseCost.subtract(discountAmount);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }

        return new QuoteResponse(
                matched.name(),
                baseCost,
                discountAmount,
                total,
                voucher.orElse(null)
        );
    }

    private void enforceRejectRule(Parcel parcel) {
        if (parcel.weightKg().compareTo(REJECT_WEIGHT) > 0) {
            throw new RejectedParcelException("Parcel rejected: weight exceeds 50kg");
        }
    }

    private PricingRule heavyRule() {
        return new PricingRule() {
            @Override
            public int priority() {
                return 2;
            }

            @Override
            public boolean matches(Parcel parcel) {
                return parcel.weightKg().compareTo(HEAVY_WEIGHT) > 0;
            }

            @Override
            public BigDecimal compute(Parcel parcel) {
                return HEAVY_RATE.multiply(parcel.weightKg());
            }

            @Override
            public String name() {
                return "Heavy Parcel";
            }
        };
    }

    private PricingRule smallRule() {
        return new PricingRule() {
            @Override
            public int priority() {
                return 3;
            }

            @Override
            public boolean matches(Parcel parcel) {
                return parcel.volumeCm3().compareTo(SMALL_VOLUME) < 0;
            }

            @Override
            public BigDecimal compute(Parcel parcel) {
                return SMALL_RATE.multiply(parcel.volumeCm3());
            }

            @Override
            public String name() {
                return "Small Parcel";
            }
        };
    }

    private PricingRule mediumRule() {
        return new PricingRule() {
            @Override
            public int priority() {
                return 4;
            }

            @Override
            public boolean matches(Parcel parcel) {
                return parcel.volumeCm3().compareTo(MEDIUM_VOLUME) < 0;
            }

            @Override
            public BigDecimal compute(Parcel parcel) {
                return MEDIUM_RATE.multiply(parcel.volumeCm3());
            }

            @Override
            public String name() {
                return "Medium Parcel";
            }
        };
    }

    private PricingRule largeRule() {
        return new PricingRule() {
            @Override
            public int priority() {
                return 5;
            }

            @Override
            public boolean matches(Parcel parcel) {
                return true;
            }

            @Override
            public BigDecimal compute(Parcel parcel) {
                return LARGE_RATE.multiply(parcel.volumeCm3());
            }

            @Override
            public String name() {
                return "Large Parcel";
            }
        };
    }
}
