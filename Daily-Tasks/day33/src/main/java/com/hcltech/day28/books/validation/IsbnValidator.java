package com.hcltech.day28.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Locale;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }

        String isbn = value.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (isbn.matches("\\d{13}")) {
            return isValidIsbn13(isbn);
        }
        if (isbn.matches("\\d{9}[\\dX]")) {
            return isValidIsbn10(isbn);
        }
        return false;
    }

    private boolean isValidIsbn13(String isbn) {
        int weightedSum = 0;
        for (int i = 0; i < 12; i++) {
            weightedSum += (isbn.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
        }
        int checkDigit = (10 - weightedSum % 10) % 10;
        return checkDigit == isbn.charAt(12) - '0';
    }

    private boolean isValidIsbn10(String isbn) {
        int weightedSum = 0;
        for (int i = 0; i < 10; i++) {
            int digit = i == 9 && isbn.charAt(i) == 'X' ? 10 : isbn.charAt(i) - '0';
            weightedSum += (10 - i) * digit;
        }
        return weightedSum % 11 == 0;
    }
}
