package com.auction.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MoneyFormatterTest {

    @Test
    void formatUsesCommaGroupingAndOptionalDecimals() {
        assertEquals("5,000,000", MoneyFormatter.format(5_000_000));
        assertEquals("1,234,567.89", MoneyFormatter.format(1_234_567.89));
        assertEquals("10.5", MoneyFormatter.format(10.5));
        assertEquals("0", MoneyFormatter.format(0));
    }

    @Test
    void formatUsdAppendsUsdSuffix() {
        assertEquals("50,000 USD", MoneyFormatter.formatUsd(50_000));
        assertEquals("5,000,000 USD", MoneyFormatter.formatUsd(5_000_000));
    }

    @Test
    void formatCompactUsdUsesMillionAndBillion() {
        assertEquals("5M USD", MoneyFormatter.formatCompactUsd(5_000_000));
        assertEquals("100M USD", MoneyFormatter.formatCompactUsd(100_000_000));
        assertEquals("1.25B USD", MoneyFormatter.formatCompactUsd(1_250_000_000));
        assertEquals("950,000 USD", MoneyFormatter.formatCompactUsd(950_000));
    }

    @Test
    void parseUsdAcceptsFormattedAndPlainInputs() {
        assertEquals(5_000_000.0, MoneyFormatter.parseUsd("5,000,000"), 0.0001);
        assertEquals(5_000_000.0, MoneyFormatter.parseUsd("5,000,000 USD"), 0.0001);
        assertEquals(1_234.5, MoneyFormatter.parseUsd("$1,234.50"), 0.0001);
        assertEquals(500.0, MoneyFormatter.parseUsd(" 500 usd "), 0.0001);
    }

    @Test
    void parseUsdRejectsInvalidInputs() {
        assertThrows(NumberFormatException.class, () -> MoneyFormatter.parseUsd(null));
        assertThrows(NumberFormatException.class, () -> MoneyFormatter.parseUsd(""));
        assertThrows(NumberFormatException.class, () -> MoneyFormatter.parseUsd("USD"));
        assertThrows(NumberFormatException.class, () -> MoneyFormatter.parseUsd("1.2.3"));
        assertThrows(NumberFormatException.class, () -> MoneyFormatter.parseUsd("abc"));
    }
}
