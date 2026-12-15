package com.amrutha.pacs008validator.service;

import com.amrutha.pacs008validator.model.PaymentMessage;
import com.amrutha.pacs008validator.model.ScreeningResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class SanctionsScreeningServiceTest {

    private final SanctionsScreeningService screening = new SanctionsScreeningService();

    private PaymentMessage paymentTo(String creditorName) {
        return new PaymentMessage("MSG-1", "8a562c67-ca16-48ba-b074-65581be6f011",
                new BigDecimal("1000"), "USD", "Sakura Trading Co Ltd", creditorName,
                "BANKJPJT", "BANKUS33");
    }

    @Test
    void cleanNamesAreClear() {
        ScreeningResult result = screening.screen(paymentTo("Pacific Imports LLC"));
        assertThat(result.status()).isEqualTo("CLEAR");
    }

    @Test
    void differentCompanySuffixStillMatches() {
        ScreeningResult result = screening.screen(paymentTo("John Shipping Limited"));
        assertThat(result.status()).isEqualTo("HIT");
        assertThat(result.hits().get(0).score()).isEqualTo(1.0);
    }

    @Test
    void misspelledNameIsCaughtByFuzzyMatch() {
        ScreeningResult result = screening.screen(paymentTo("Jon Shipping Ltd"));
        assertThat(result.status()).isEqualTo("HIT");
        assertThat(result.hits().get(0).listedName()).isEqualTo("John Shipping Ltd");
    }

    @Test
    void normalizeRemovesPunctuationAndSuffixes() {
        assertThat(SanctionsScreeningService.normalize("John Shipping, Ltd."))
                .isEqualTo("JOHN SHIPPING");
    }
}