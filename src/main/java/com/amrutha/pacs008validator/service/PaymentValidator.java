package com.amrutha.pacs008validator.service;

import com.amrutha.pacs008validator.model.PaymentMessage;
import com.amrutha.pacs008validator.model.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class PaymentValidator {

    // BIC: 4 letters bank, 2 letters country, 2 chars location, optional 3 chars branch
    private static final Pattern BIC =
            Pattern.compile("^[A-Z]{4}[A-Z]{2}[A-Z0-9]{2}([A-Z0-9]{3})?$");
    private static final Pattern CURRENCY = Pattern.compile("^[A-Z]{3}$");
    // UETR is a UUID version 4
    private static final Pattern UETR = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");

    public ValidationResult validate(PaymentMessage p) {
        List<String> errors = new ArrayList<>();

        if (isBlank(p.msgId())) errors.add("MsgId is missing");
        if (isBlank(p.uetr()) || !UETR.matcher(p.uetr()).matches())
            errors.add("UETR is missing or not a valid UUID v4");
        if (p.amount() == null || p.amount().signum() <= 0)
            errors.add("Amount must be greater than 0");
        if (isBlank(p.currency()) || !CURRENCY.matcher(p.currency()).matches())
            errors.add("Currency must be a 3-letter ISO code");
        if (isBlank(p.debtorName())) errors.add("Debtor name is missing");
        if (isBlank(p.creditorName())) errors.add("Creditor name is missing");
        if (isBlank(p.debtorBic()) || !BIC.matcher(p.debtorBic()).matches())
            errors.add("Debtor agent BIC is invalid");
        if (isBlank(p.creditorBic()) || !BIC.matcher(p.creditorBic()).matches())
            errors.add("Creditor agent BIC is invalid");

        return new ValidationResult(p.msgId(), errors.isEmpty(), errors);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}