package com.amrutha.pacs008validator.service;

import com.amrutha.pacs008validator.model.PaymentMessage;
import com.amrutha.pacs008validator.model.ScreeningHit;
import com.amrutha.pacs008validator.model.ScreeningResult;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SanctionsScreeningService {

    private static final double MATCH_THRESHOLD = 0.85;
    private static final Set<String> STOP_WORDS =
            Set.of("LTD", "LIMITED", "LLC", "INC", "CO", "CORP", "COMPANY");

    private final List<String[]> entries = new ArrayList<>();

    public SanctionsScreeningService() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource("sanctions/sanctions-list.csv").getInputStream(),
                StandardCharsets.UTF_8))) {
            reader.lines().skip(1)
                    .filter(line -> !line.isBlank())
                    .forEach(line -> entries.add(line.split(",")));
        } catch (IOException e) {
            throw new IllegalStateException("Could not load sanctions list", e);
        }
    }

    public ScreeningResult screen(PaymentMessage p) {
        List<ScreeningHit> hits = new ArrayList<>();
        check("DEBTOR", p.debtorName(), hits);
        check("CREDITOR", p.creditorName(), hits);
        return new ScreeningResult(p.msgId(), hits.isEmpty() ? "CLEAR" : "HIT", hits);
    }

    private void check(String party, String name, List<ScreeningHit> hits) {
        if (name == null || name.isBlank()) return;
        String normalizedName = normalize(name);
        for (String[] entry : entries) {
            String listed = normalize(entry[0]);
            double score = normalizedName.contains(listed) ? 1.0 : similarity(normalizedName, listed);
            if (score >= MATCH_THRESHOLD) {
                hits.add(new ScreeningHit(party, name, entry[0], entry[1],
                        Math.round(score * 100) / 100.0));
            }
        }
    }

    // Uppercase, remove punctuation and company suffixes like LTD / LLC
    static String normalize(String s) {
        String cleaned = s.toUpperCase().replaceAll("[^A-Z0-9 ]", " ");
        return Arrays.stream(cleaned.split("\\s+"))
                .filter(word -> !word.isBlank() && !STOP_WORDS.contains(word))
                .collect(Collectors.joining(" "));
    }

    // 1.0 = identical, 0.0 = completely different (based on Levenshtein distance)
    static double similarity(String a, String b) {
        int max = Math.max(a.length(), b.length());
        if (max == 0) return 1.0;
        return 1.0 - (double) levenshtein(a, b) / max;
    }

    static int levenshtein(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] curr = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            curr[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[b.length()];
    }
}