package com.auction.client.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class MoneyInputFormatterTest {

    @Test
    void formatsIntegerDigitsWithCommas() {
        assertEquals("", MoneyInputFormatter.formatEditableAmount(""));
        assertEquals("5", MoneyInputFormatter.formatEditableAmount("5"));
        assertEquals("500", MoneyInputFormatter.formatEditableAmount("500"));
        assertEquals("5,000", MoneyInputFormatter.formatEditableAmount("5000"));
        assertEquals("5,000,000", MoneyInputFormatter.formatEditableAmount("5000000"));
        assertEquals("5,000", MoneyInputFormatter.formatEditableAmount("005000"));
        assertEquals("0", MoneyInputFormatter.formatEditableAmount("0"));
        assertEquals("0", MoneyInputFormatter.formatEditableAmount("000"));
    }

    @Test
    void preservesValidDecimalInput() {
        assertEquals("5,000.", MoneyInputFormatter.formatEditableAmount("5000."));
        assertEquals("5,000.5", MoneyInputFormatter.formatEditableAmount("5000.5"));
        assertEquals("5,000.50", MoneyInputFormatter.formatEditableAmount("5000.50"));
        assertEquals("0.5", MoneyInputFormatter.formatEditableAmount(".5"));
        assertEquals("0.5", MoneyInputFormatter.formatEditableAmount("0.5"));
    }

    @Test
    void rejectsInvalidInput() {
        assertNull(MoneyInputFormatter.formatEditableAmount("abc"));
        assertNull(MoneyInputFormatter.formatEditableAmount("5000.123"));
        assertNull(MoneyInputFormatter.formatEditableAmount("50.0.1"));
        assertNull(MoneyInputFormatter.formatEditableAmount("-500"));
    }

    @Test
    void computeCaretPositionTracksTypedAndDeletedDigits() {
        assertEquals(5, MoneyInputFormatter.computeCaretPosition("5000", 4, "5,000"));
        assertEquals(2, MoneyInputFormatter.computeCaretPosition("51,000,000", 2, "51,000,000"));
        assertEquals(3, MoneyInputFormatter.computeCaretPosition("5,00", 4, "500"));
        assertEquals(7, MoneyInputFormatter.computeCaretPosition("5000.5", 6, "5,000.5"));
    }
}
