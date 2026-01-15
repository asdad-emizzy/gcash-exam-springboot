package com.gcashexam.demo.parcel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ParcelQuoteServiceTest {

    private VoucherClient voucherClient;
    private ParcelQuoteService service;

    @BeforeEach
    void setup() {
        voucherClient = mock(VoucherClient.class);
        service = new ParcelQuoteService(voucherClient);
    }

    @Test
    void rejects_whenWeightExceeds50kg() {
        ParcelRequest request = new ParcelRequest(new BigDecimal("50.01"), new BigDecimal("10"), new BigDecimal("10"), new BigDecimal("10"), null);

        assertThatThrownBy(() -> service.quote(request))
                .isInstanceOf(RejectedParcelException.class)
                .hasMessageContaining("50kg");
    }

    @Test
    void heavyParcel_ruleApplied() {
        ParcelRequest request = new ParcelRequest(new BigDecimal("15"), new BigDecimal("10"), new BigDecimal("10"), new BigDecimal("10"), null);

        QuoteResponse response = service.quote(request);

        assertThat(response.ruleApplied()).isEqualTo("Heavy Parcel");
        assertThat(response.baseCost()).isEqualByComparingTo("300.00");
        assertThat(response.totalCost()).isEqualByComparingTo("300.00");
    }

    @Test
    void smallParcel_ruleApplied() {
        ParcelRequest request = new ParcelRequest(new BigDecimal("5"), new BigDecimal("10"), new BigDecimal("10"), new BigDecimal("10"), null);

        QuoteResponse response = service.quote(request);

        assertThat(response.ruleApplied()).isEqualTo("Small Parcel");
        assertThat(response.baseCost()).isEqualByComparingTo("30.00");
    }

    @Test
    void mediumParcel_ruleApplied() {
        ParcelRequest request = new ParcelRequest(new BigDecimal("5"), new BigDecimal("10"), new BigDecimal("15"), new BigDecimal("15"), null);

        QuoteResponse response = service.quote(request);

        assertThat(response.ruleApplied()).isEqualTo("Medium Parcel");
        assertThat(response.baseCost()).isEqualByComparingTo("90.00");
    }

    @Test
    void largeParcel_ruleApplied() {
        ParcelRequest request = new ParcelRequest(new BigDecimal("5"), new BigDecimal("20"), new BigDecimal("20"), new BigDecimal("20"), null);

        QuoteResponse response = service.quote(request);

        assertThat(response.ruleApplied()).isEqualTo("Large Parcel");
        assertThat(response.baseCost()).isEqualByComparingTo("400.00");
    }

    @Test
    void appliesVoucherDiscount_whenValid() {
        ParcelRequest request = new ParcelRequest(new BigDecimal("15"), new BigDecimal("10"), new BigDecimal("10"), new BigDecimal("10"), "MYNT");
        VoucherInfo voucherInfo = new VoucherInfo("MYNT", new BigDecimal("0.10"), LocalDate.now().plusDays(1), true);
        when(voucherClient.fetch("MYNT")).thenReturn(Optional.of(voucherInfo));

        QuoteResponse response = service.quote(request);

        assertThat(response.discountAmount()).isEqualByComparingTo("30.00");
        assertThat(response.totalCost()).isEqualByComparingTo("270.00");
        assertThat(response.voucher()).isNotNull();
    }

    @Test
    void ignoresVoucher_whenExpired() {
        ParcelRequest request = new ParcelRequest(new BigDecimal("15"), new BigDecimal("10"), new BigDecimal("10"), new BigDecimal("10"), "OLD");
        VoucherInfo voucherInfo = new VoucherInfo("OLD", new BigDecimal("0.50"), LocalDate.now().minusDays(1), false);
        when(voucherClient.fetch("OLD")).thenReturn(Optional.of(voucherInfo));

        QuoteResponse response = service.quote(request);

        assertThat(response.discountAmount()).isEqualByComparingTo("0.00");
        assertThat(response.totalCost()).isEqualByComparingTo("300.00");
    }
}
