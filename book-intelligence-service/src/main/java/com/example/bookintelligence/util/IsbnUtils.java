package com.example.bookintelligence.util;

import com.example.bookintelligence.exception.InvalidIsbnException;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class IsbnUtils {
    private static final Pattern ISBN_PATTERN = Pattern.compile("(?i)(?:ISBN(?:-1[03])?:?\\s*)?((?:97[89][\\s-]?)?\\d[\\d\\s-]{8,15}[\\dX])");

    private IsbnUtils() {
    }

    public static String normalizeOrThrow(String isbn) {
        String normalized = normalize(isbn);
        if (!isValid(normalized)) {
            throw new InvalidIsbnException(isbn);
        }
        return normalized;
    }

    public static String normalize(String isbn) {
        if (isbn == null) {
            return "";
        }
        return isbn.replaceAll("[^0-9Xx]", "").toUpperCase();
    }

    public static boolean isValid(String isbn) {
        String normalized = normalize(isbn);
        return isValidIsbn10(normalized) || isValidIsbn13(normalized);
    }

    public static boolean isValidIsbn10(String isbn) {
        String normalized = normalize(isbn);
        if (!normalized.matches("\\d{9}[\\dX]")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            char c = normalized.charAt(i);
            int value = c == 'X' ? 10 : Character.digit(c, 10);
            sum += value * (10 - i);
        }
        return sum % 11 == 0;
    }

    public static boolean isValidIsbn13(String isbn) {
        String normalized = normalize(isbn);
        if (!normalized.matches("\\d{13}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            int value = Character.digit(normalized.charAt(i), 10);
            sum += value * (i % 2 == 0 ? 1 : 3);
        }
        return sum % 10 == 0;
    }

    public static Optional<String> findFirstValid(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        Matcher matcher = ISBN_PATTERN.matcher(text);
        while (matcher.find()) {
            String candidate = normalize(matcher.group(1));
            if (isValid(candidate)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }
}
