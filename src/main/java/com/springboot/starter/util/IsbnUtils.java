package com.springboot.starter.util;

public final class IsbnUtils {

    private IsbnUtils() {}

    public static String normalize(String raw) {
        if (raw == null) return null;
        return raw.replaceAll("[^0-9]", "");
    }

    public static boolean isValidIsbn13(String digitsOnly) {
        if (digitsOnly == null) return false;
        if (!digitsOnly.matches("\\d{13}")) return false;
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int d = Character.getNumericValue(digitsOnly.charAt(i));
            sum += (i % 2 == 0) ? d : d * 3;
        }
        int mod = sum % 10;
        int check = (10 - mod) % 10;
        int last = Character.getNumericValue(digitsOnly.charAt(12));
        return check == last;
    }
}
