package com.auction.client;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class MoneyFormatter {
    private static final double ONE_MILLION = 1_000_000d;
    private static final double ONE_BILLION = 1_000_000_000d;
    private static final DecimalFormat FORMATTER = createFormatter();
    private static final DecimalFormat COMPACT_FORMATTER = createCompactFormatter();

    private MoneyFormatter() {
    }

    public static String format(double amount) {
        synchronized (FORMATTER) {
            return FORMATTER.format(amount);
        }
    }

    public static String formatUsd(double amount) {
        return format(amount) + " USD";
    }

    public static String formatCompactUsd(double amount) {
        if (amount >= ONE_BILLION) {
            return formatCompact(amount / ONE_BILLION) + "B USD";
        }
        if (amount >= ONE_MILLION) {
            return formatCompact(amount / ONE_MILLION) + "M USD";
        }
        return formatUsd(amount);
    }

    public static double parseUsd(String text) {
        if (text == null) {
            throw new NumberFormatException("Amount is null");
        }
        String normalized = text.trim()
                .replaceAll("(?i)USD", "")
                .replace("$", "")
                .replace(",", "")
                .trim();
        if (normalized.isEmpty()) {
            throw new NumberFormatException("Amount is empty");
        }
        double value = Double.parseDouble(normalized);
        if (!Double.isFinite(value)) {
            throw new NumberFormatException("Amount is not finite");
        }
        return value;
    }

    private static String formatCompact(double amount) {
        synchronized (COMPACT_FORMATTER) {
            return COMPACT_FORMATTER.format(amount);
        }
    }

    private static DecimalFormat createFormatter() {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat formatter = new DecimalFormat("#,##0.##", symbols);
        formatter.setGroupingUsed(true);
        return formatter;
    }

    private static DecimalFormat createCompactFormatter() {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat formatter = new DecimalFormat("0.##", symbols);
        formatter.setGroupingUsed(false);
        return formatter;
    }
}
