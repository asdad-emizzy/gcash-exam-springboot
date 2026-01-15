package com.gcashexam.demo.parcel;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parcel")
public class ParcelController {

    private final ParcelQuoteService parcelQuoteService;

    public ParcelController(ParcelQuoteService parcelQuoteService) {
        this.parcelQuoteService = parcelQuoteService;
    }

    @PostMapping("/quote")
    @ResponseStatus(HttpStatus.OK)
    public QuoteResponse quote(@Valid @RequestBody ParcelRequest request) {
        return parcelQuoteService.quote(request);
    }
}
