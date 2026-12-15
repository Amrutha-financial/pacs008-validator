package com.amrutha.pacs008validator.service;

import com.amrutha.pacs008validator.model.PaymentMessage;
import com.amrutha.pacs008validator.model.ValidationResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentValidatorTest {

    private final PaymentValidator validator = new PaymentValidator();

    private PaymentMessage payment(BigDecimal amount, String currency, String debtorBic) {
        return new PaymentMessage("MSG-1", "8a562c67-ca16-48ba-b074-65581be6f011",
                amount, currency, "Sakura Trading Co Ltd", "Pacific Imports LLC",
                debtorBic, "BANKUS33");
    }

    @Test
    void validPaymentPasses() {
        ValidationResult result = validator.validate(payment(new BigDecimal("25000.00"), "USD", "BANKJPJT"));
        assertThat(result.valid()).isTrue();
        assertThat(result.errors()).isEmpty();
    }

    @Test
    void negativeAmountFails() {
        ValidationResult result = validator.validate(payment(new BigDecimal("-5"), "USD", "BANKJPJT"));
        assertThat(result.valid()).isFalse();
        assertThat(result.errors()).contains("Amount must be greater than 0");
    }

    @Test
    void elevenCharacterBicIsValid() {
        ValidationResult result = validator.validate(payment(new BigDecimal("100"), "USD", "BANKJPJTXXX"));
        assertThat(result.valid()).isTrue();
    }

    @Test
    void collectsAllErrorsNotJustTheFirst() {
        ValidationResult result = validator.validate(payment(new BigDecimal("0"), "US", "BANK1"));
        assertThat(result.errors()).hasSize(3);
    }
}