package com.amrutha.pacs008validator.model;

import java.math.BigDecimal;

public record PaymentMessage(
        String msgId,
        String uetr,
        BigDecimal amount,
        String currency,
        String debtorName,
        String creditorName,
        String debtorBic,
        String creditorBic) {
}