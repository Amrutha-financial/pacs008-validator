package com.amrutha.pacs008validator.model;

import java.util.List;

public record ValidationResult(String msgId, boolean valid, List<String> errors) {
}