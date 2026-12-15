package com.amrutha.pacs008validator.model;

public record ScreeningHit(String party, String partyName, String listedName,
                           String list, double score) {
}