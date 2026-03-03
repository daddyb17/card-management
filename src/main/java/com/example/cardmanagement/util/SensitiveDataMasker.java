package com.example.cardmanagement.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SensitiveDataMasker {
    private static final Pattern LONG_DIGITS = Pattern.compile("\\b\\d{12,19}\\b");
    private static final Pattern IC_NO_FIELD = Pattern.compile("(?i)(\"icNo\"\\s*:\\s*\")([^\"]+)(\")");
    private static final Pattern EMAIL_FIELD = Pattern.compile("(?i)(\"email\"\\s*:\\s*\")([^\"]+)(\")");
    private static final Pattern PHONE_FIELD = Pattern.compile("(?i)(\"phone\"\\s*:\\s*\")([^\"]+)(\")");

    private SensitiveDataMasker() {
    }

    public static String mask(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }

        String masked = maskLongDigits(value);
        masked = IC_NO_FIELD.matcher(masked).replaceAll("$1***$3");
        masked = maskByPattern(masked, EMAIL_FIELD, SensitiveDataMasker::maskEmail);
        return maskByPattern(masked, PHONE_FIELD, SensitiveDataMasker::maskPhone);
    }

    private static String maskLongDigits(String input) {
        Matcher matcher = LONG_DIGITS.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String token = matcher.group();
            matcher.appendReplacement(sb, PanUtil.maskNumericToken(token));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String maskByPattern(String input, Pattern pattern, java.util.function.Function<String, String> masker) {
        Matcher matcher = pattern.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String replacement = matcher.group(1) + masker.apply(matcher.group(2)) + matcher.group(3);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String maskEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) {
            return "***";
        }
        String prefix = email.substring(0, 1);
        String domain = atIndex < email.length() - 1 ? email.substring(atIndex) : "";
        return prefix + "***" + domain;
    }

    private static String maskPhone(String phone) {
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() <= 2) {
            return "***";
        }
        return "***" + digits.substring(digits.length() - 2);
    }
}
