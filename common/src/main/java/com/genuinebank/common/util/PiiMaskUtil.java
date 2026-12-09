package com.genuinebank.common.util;

public final class PiiMaskUtil {

    private PiiMaskUtil() {
    }

    public static String maskSsn(String ssn) {
        if (ssn == null || ssn.isEmpty()) {
            return "";
        }
        String digits = ssn.replaceAll("[^0-9]", "");
        if (digits.length() < 4) {
            return "***--**" + digits;
        }
        return "***--**" + digits.substring(digits.length() - 4);
    }

    public static String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            return "";
        }
        String digits = accountNumber.replaceAll("[^0-9]", "");
        if (digits.length() <= 4) {
            return "****" + digits;
        }
        return "****" + digits.substring(digits.length() - 4);
    }

    public static String maskCardNumber(String cardNumber) {
        return maskAccountNumber(cardNumber);
    }

    public static String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "";
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) {
            return "***@" + email.substring(atIndex + 1);
        }
        String local = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        return local.charAt(0) + "***e" + domain;
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return "";
        }
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() <= 4) {
            return "***-***-" + digits;
        }
        return "***-***-" + digits.substring(digits.length() - 4);
    }

    public static String maskName(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        String[] parts = name.trim().split("\\s+");
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                masked.append(' ');
            }
            String part = parts[i];
            if (part.length() <= 1) {
                masked.append(part);
            } else {
                masked.append(part.charAt(0)).append("***");
            }
        }
        return masked.toString();
    }
}