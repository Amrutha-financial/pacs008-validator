package com.amrutha.pacs008validator.model;

import java.util.List;

public record ScreeningResult(String msgId, String status, List<ScreeningHit> hits) {
}