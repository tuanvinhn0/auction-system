package com.auction.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BidIncrementUtilTest {

    @Test
    void shouldReturnExpectedUsdIncrementForAllPriceBands() {
        assertEquals(2.0, BidIncrementUtil.calculateIncrement(-10.0));
        assertEquals(2.0, BidIncrementUtil.calculateIncrement(0.0));
        assertEquals(2.0, BidIncrementUtil.calculateIncrement(49.99));

        assertEquals(5.0, BidIncrementUtil.calculateIncrement(50.0));
        assertEquals(5.0, BidIncrementUtil.calculateIncrement(99.99));

        assertEquals(10.0, BidIncrementUtil.calculateIncrement(100.0));
        assertEquals(10.0, BidIncrementUtil.calculateIncrement(499.99));

        assertEquals(25.0, BidIncrementUtil.calculateIncrement(500.0));
        assertEquals(25.0, BidIncrementUtil.calculateIncrement(999.99));

        assertEquals(50.0, BidIncrementUtil.calculateIncrement(1_000.0));
        assertEquals(50.0, BidIncrementUtil.calculateIncrement(4_999.99));

        assertEquals(100.0, BidIncrementUtil.calculateIncrement(5_000.0));
        assertEquals(100.0, BidIncrementUtil.calculateIncrement(9_999.99));

        assertEquals(500.0, BidIncrementUtil.calculateIncrement(10_000.0));
        assertEquals(500.0, BidIncrementUtil.calculateIncrement(49_999.99));

        assertEquals(1_000.0, BidIncrementUtil.calculateIncrement(50_000.0));
        assertEquals(1_000.0, BidIncrementUtil.calculateIncrement(99_999.99));

        assertEquals(5_000.0, BidIncrementUtil.calculateIncrement(100_000.0));
        assertEquals(5_000.0, BidIncrementUtil.calculateIncrement(999_999.99));

        assertEquals(10_000.0, BidIncrementUtil.calculateIncrement(1_000_000.0));
        assertEquals(10_000.0, BidIncrementUtil.calculateIncrement(5_000_000.0));
    }
}
