package com.gcashexam.demo.parcel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.util.Timeout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class VoucherClient {
    private static final Logger log = LoggerFactory.getLogger(VoucherClient.class);
    private static final int RATE_SCALE = 4;

    private final RestClient restClient;
    private final String baseUrl;

    public VoucherClient(RestClient.Builder builder,
                         @Value("${voucher.api.base-url}") String baseUrl) {
        RequestConfig config = RequestConfig.custom()
            .setConnectTimeout(Timeout.ofSeconds(2))
            .setResponseTimeout(Timeout.ofSeconds(2))
            .setConnectionRequestTimeout(Timeout.ofSeconds(2))
            .build();

        CloseableHttpClient httpClient = HttpClients.custom()
            .setDefaultRequestConfig(config)
            .build();

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);

        this.restClient = builder
            .requestFactory(factory)
            .build();
        this.baseUrl = baseUrl;
    }

    public Optional<VoucherInfo> fetch(String voucherCode) {
        if (voucherCode == null || voucherCode.isBlank()) {
            return Optional.empty();
        }

        try {
            VoucherResponse response = restClient.get()
                    .uri(baseUrl + "/voucher/{code}", voucherCode)
                    .retrieve()
                    .body(VoucherResponse.class);

            if (response == null || response.voucher() == null) {
                return Optional.empty();
            }

            VoucherPayload payload = response.voucher();
            BigDecimal rawDiscount = payload.discount() == null ? BigDecimal.ZERO : payload.discount();
            BigDecimal discountRate = normalizeDiscount(rawDiscount);
            LocalDate expiry = payload.expiry();

            boolean notExpired = expiry == null || !expiry.isBefore(LocalDate.now());
            boolean hasDiscount = discountRate.compareTo(BigDecimal.ZERO) > 0;

            return Optional.of(new VoucherInfo(
                    payload.code(),
                    discountRate,
                    expiry,
                    notExpired && hasDiscount
            ));
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() != HttpStatus.NOT_FOUND) {
                log.warn("Voucher lookup failed for code {}: {}", voucherCode, e.getStatusCode());
            }
            return Optional.empty();
        } catch (RestClientException e) {
            log.warn("Voucher lookup failed for code {}: {}", voucherCode, e.getMessage());
            return Optional.empty();
        }
    }

    private BigDecimal normalizeDiscount(BigDecimal raw) {
        if (raw.compareTo(BigDecimal.ONE) > 0) {
            return raw.divide(new BigDecimal("100"), RATE_SCALE, RoundingMode.HALF_UP);
        }
        return raw.setScale(RATE_SCALE, RoundingMode.HALF_UP);
    }
}
