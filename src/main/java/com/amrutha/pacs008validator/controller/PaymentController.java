package com.amrutha.pacs008validator.controller;

import com.amrutha.pacs008validator.model.ValidationResult;
import com.amrutha.pacs008validator.service.Pacs008Parser;
import com.amrutha.pacs008validator.service.Pacs008Transformer;
import com.amrutha.pacs008validator.service.PaymentValidator;
import com.amrutha.pacs008validator.service.SanctionsScreeningService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final Pacs008Parser parser;
    private final PaymentValidator validator;
    private final SanctionsScreeningService screening;
    private final Pacs008Transformer transformer;

    public PaymentController(Pacs008Parser parser, PaymentValidator validator,
                             SanctionsScreeningService screening, Pacs008Transformer transformer) {
        this.parser = parser;
        this.validator = validator;
        this.screening = screening;
        this.transformer = transformer;
    }

    @PostMapping(value = "/validate",
            consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE})
    public ResponseEntity<?> validate(@RequestBody String xml) {
        try {
            return ResponseEntity.ok(validator.validate(parser.parse(xml)));
        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @PostMapping(value = "/screen",
            consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE})
    public ResponseEntity<?> screen(@RequestBody String xml) {
        try {
            return ResponseEntity.ok(screening.screen(parser.parse(xml)));
        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @PostMapping(value = "/transform",
            consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE},
            produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> transform(@RequestBody String xml) {
        try {
            return ResponseEntity.ok(transformer.transform(xml));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private ResponseEntity<ValidationResult> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(new ValidationResult(null, false, List.of(e.getMessage())));
    }
}