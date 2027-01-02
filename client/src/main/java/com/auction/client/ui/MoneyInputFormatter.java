package com.auction.client.ui;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

public final class MoneyInputFormatter {
    private static final int GROUP_SIZE = 3;
    private static final String VALID_EDITABLE_PATTERN = "^\\d*(\\.\\d{0,2})?$";

    private MoneyInputFormatter() {
    }

    public static void install(TextField field) {
        if (field == null) {
            return;
        }
        String initialText = field.getText();
        field.setTextFormatter(new TextFormatter<String>(MoneyInputFormatter::filterChange));
        if (initialText != null && !initialText.isEmpty()) {
            String formatted = formatEditableAmount(initialText);
            if (formatted != null) {
                field.setText(formatted);
            }
        }
    }

    private static TextFormatter.Change filterChange(TextFormatter.Change change) {
        if (!change.isContentChange()) {
            return change;
        }
        String controlNewText = change.getControlNewText();
        String formatted = formatEditableAmount(controlNewText);
        if (formatted == null) {
            return null;
        }
        int newCaret = computeCaretPosition(controlNewText, change.getCaretPosition(), formatted);
        change.setRange(0, change.getControlText().length());
        change.setText(formatted);
        change.setCaretPosition(newCaret);
        change.setAnchor(newCaret);
        return change;
    }

    public static String formatEditableAmount(String raw) {
        if (raw == null) {
            return null;
        }
        String stripped = raw.replace(",", "");
        if (stripped.isEmpty()) {
            return "";
        }
        if (!stripped.matches(VALID_EDITABLE_PATTERN)) {
            return null;
        }

        int dotIndex = stripped.indexOf('.');
        String intPart = dotIndex >= 0 ? stripped.substring(0, dotIndex) : stripped;
        String decPart = dotIndex >= 0 ? stripped.substring(dotIndex) : "";

        intPart = intPart.replaceFirst("^0+(?!$)", "");
        if (intPart.isEmpty()) {
            intPart = "0";
        }

        return groupThousands(intPart) + decPart;
    }

    public static int computeCaretPosition(String unformattedTarget, int rawCaret, String formatted) {
        if (formatted == null || formatted.isEmpty()) {
            return 0;
        }
        String target = unformattedTarget == null ? "" : unformattedTarget;
        int clampedCaret = Math.max(0, Math.min(rawCaret, target.length()));
        int nonCommasAfter = 0;
        for (int i = clampedCaret; i < target.length(); i++) {
            if (target.charAt(i) != ',') {
                nonCommasAfter++;
            }
        }

        int pos = formatted.length();
        int remaining = nonCommasAfter;
        while (pos > 0 && remaining > 0) {
            pos--;
            if (formatted.charAt(pos) != ',') {
                remaining--;
            }
        }
        if (pos > 0 && formatted.charAt(pos - 1) == ',') {
            pos--;
        }
        return pos;
    }

    private static String groupThousands(String digits) {
        int len = digits.length();
        if (len <= GROUP_SIZE) {
            return digits;
        }
        StringBuilder sb = new StringBuilder(len + (len - 1) / GROUP_SIZE);
        int firstGroupLen = len % GROUP_SIZE;
        if (firstGroupLen == 0) {
            firstGroupLen = GROUP_SIZE;
        }
        sb.append(digits, 0, firstGroupLen);
        for (int i = firstGroupLen; i < len; i += GROUP_SIZE) {
            sb.append(',').append(digits, i, i + GROUP_SIZE);
        }
        return sb.toString();
    }
}
