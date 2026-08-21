package com.meorang.api.collection.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Locale;

final class ObservationFingerprint {

    private ObservationFingerprint() {
    }

    static String create(String styleSlug, java.time.OffsetDateTime observedAt, String content) {
        String normalizedContent = Normalizer.normalize(content, Normalizer.Form.NFKC)
            .toLowerCase(Locale.ROOT)
            .replaceAll("\\s+", " ")
            .trim();
        String source = styleSlug + "|"
            + observedAt.toInstant().truncatedTo(ChronoUnit.SECONDS) + "|"
            + normalizedContent;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(source.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다.", exception);
        }
    }
}
