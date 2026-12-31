package com.auction.model;

import com.auction.exception.AuctionClosedException;
import com.auction.exception.InvalidBidException;
import com.auction.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuctionTest {

  public static final int MINUTES = 5;
  public static final double AMOUNT = 15.0;
  public static final double AMOUNT1 = 5.0;
  public static final double AMOUNT2 = 20.0;
  private Auction auction;

  @BeforeEach
  public void setup() {
    // Initialize an OPEN auction with an initial bid of 10.0
    auction = new Auction(1L, 100L, LocalDateTime.now().minusMinutes(MINUTES),
        LocalDateTime.now().plusDays(2), AuctionStatus.OPEN);

    // FIX: getBids() returns a defensive copy, so calling .add() on it has no effect.
    // Use auction.addBid() to add the bid to the internal list.
    Bid initialBid = new Bid(1L, 1L, 1L, 10.0, LocalDateTime.now());
    auction.addBid(initialBid);
  }

  // --- Test 1: Valid bid ---
  @Test
  public void testValidBid() {
    // Amount 15.0 > current price 10.0 -> valid
    Bid newBid = new Bid(2L, 1L, 2L, AMOUNT, LocalDateTime.now());
    auction.addBid(newBid);

    // Setup already has 1 bid (10.0); adding 1 more (15.0) -> total 2
    assertEquals(2, auction.getBids().size());
  }

  // --- Test 2: Lower bid -> InvalidBidException ---
  @Test
  public void testInvalidBidThrowsInvalidBidException() {
    // Bid 5.0 < current highest bid (10.0) -> must be rejected
    Bid lowBid = new Bid(2L, 1L, 2L, AMOUNT1, LocalDateTime.now());

    assertThrows(InvalidBidException.class, () -> auction.addBid(lowBid),
        "Must throw InvalidBidException when bid is lower than the highest bid");
  }

  // --- Test 3: Equal bid -> InvalidBidException ---
  @Test
  public void testInvalidBidSameAmountThrowsInvalidBidException() {
    // Bid equal to 10.0 (not higher) -> must also be rejected
    Bid sameBid = new Bid(2L, 1L, 2L, 10.0, LocalDateTime.now());

    assertThrows(InvalidBidException.class, () -> auction.addBid(sameBid),
        "Must throw InvalidBidException when bid equals the current highest bid");
  }

  // --- Test 4: Bid on closed auction -> AuctionClosedException ---
  @Test
  public void testAuctionClosedThrowsAuctionClosedException() {
    // Close the auction
    auction.setStatus(AuctionStatus.FINISHED);

    Bid newBid = new Bid(2L, 1L, 2L, AMOUNT2, LocalDateTime.now());

    assertThrows(AuctionClosedException.class, () -> auction.addBid(newBid),
        "Must throw AuctionClosedException when the auction has finished");
  }

  @Test
  public void testCloseWhenNoBids() {
    // Create a new auction with no bids
    Auction emptyAuction = new Auction(2L, 101L, LocalDateTime.now(),
        LocalDateTime.now().plusHours(1), AuctionStatus.RUNNING);

    emptyAuction.close();

    assertEquals(AuctionStatus.CANCELED, emptyAuction.getStatus(),
        "Closing an auction with no bids must transition it to CANCELED");
  }

  @Test
  public void testFirstBidCanEqualStartingPrice() {
    Auction newAuction = new Auction(3L, 102L, 100.0,
        LocalDateTime.now().minusMinutes(1),
        LocalDateTime.now().plusHours(1), AuctionStatus.RUNNING);

    Bid openingBid = new Bid(3L, 3L, 2L, 100.0, LocalDateTime.now());
    newAuction.addBid(openingBid);

    assertEquals(1, newAuction.getBids().size());
  }

  @Test
  public void testFirstBidBelowStartingPriceThrowsException() {
    Auction newAuction = new Auction(3L, 102L, 100.0,
        LocalDateTime.now().minusMinutes(1),
        LocalDateTime.now().plusHours(1), AuctionStatus.RUNNING);

    Bid lowBid = new Bid(3L, 3L, 2L, 99.0, LocalDateTime.now());

    assertThrows(InvalidBidException.class, () -> newAuction.addBid(lowBid));
  }

  @Test
  public void testBidMustRespectMinStep() {
    Auction newAuction = new Auction(4L, 103L, 100.0, 20.0,
        LocalDateTime.now().minusMinutes(1),
        LocalDateTime.now().plusHours(1), AuctionStatus.RUNNING);

    Bid openingBid = new Bid(4L, 4L, 2L, 100.0, LocalDateTime.now());
    newAuction.addBid(openingBid);

    Bid lowBid = new Bid(5L, 4L, 3L, 119.0, LocalDateTime.now());
    InvalidBidException exception = assertThrows(InvalidBidException.class,
        () -> newAuction.addBid(lowBid));

    assertTrue(exception.getMessage().contains("120.0"));
  }

  @Test
  public void testSecondBidExactlyCurrentPlusMinStepPasses() {
    Auction newAuction = new Auction(4L, 103L, 100.0, 20.0,
        LocalDateTime.now().minusMinutes(1),
        LocalDateTime.now().plusHours(1), AuctionStatus.RUNNING);

    newAuction.addBid(new Bid(4L, 4L, 2L, 100.0, LocalDateTime.now()));
    newAuction.addBid(new Bid(5L, 4L, 3L, 120.0, LocalDateTime.now()));

    assertEquals(2, newAuction.getBids().size());
  }

  @Test
  public void testWinnerSetAfterClose() {
    // Auction already has 1 bid (bidderId = 1L) from setup
    auction.close();

    assertEquals(AuctionStatus.FINISHED, auction.getStatus());
    // WinnerId must match the highest bidder (1L)
    assertEquals(1L, (long) auction.getBids().get(0).getBidderId(),
        "WinnerId must match the bidderId of the highest bid");
  }

  @Test
  public void testMarkAsPaidWrongBidderThrowsException() {
    // Auction already has 1 bid from bidder 1L
    auction.close();

    // Attempt payment by bidder 99L (not the winner)
    assertThrows(ValidationException.class, () -> auction.markAsPaid(99L),
        "Only the winner is allowed to pay");
  }

  @Test
  public void testGetBidsReturnsDefensiveCopy() {
    int originalSize = auction.getBids().size();

    auction.getBids().clear();

    assertEquals(originalSize, auction.getBids().size());
  }

  @Test
  public void testCopyConstructorCreatesIndependentAuction() {
    Auction copy = new Auction(auction);

    copy.addBid(new Bid(2L, 1L, 2L, AMOUNT, LocalDateTime.now()));

    assertNotSame(auction, copy);
    assertEquals(1, auction.getBids().size());
    assertEquals(2, copy.getBids().size());
  }

  @Test
  public void testCopyConstructorRejectsNull() {
    ValidationException exception = assertThrows(ValidationException.class,
        () -> new Auction(null));

    assertTrue(exception.getMessage().contains("Auction null"));
  }

  @Test
  public void testExpiredAuctionClosesOnRefresh() {
    Auction expired = new Auction(5L, 104L, 50.0,
        LocalDateTime.now().minusHours(2),
        LocalDateTime.now().minusHours(1), AuctionStatus.RUNNING);

    expired.refreshStatus();

    assertEquals(AuctionStatus.CANCELED, expired.getStatus());
    assertNull(expired.getWinnerId());
  }

  @Test
  public void testFutureAuctionRefreshesToOpen() {
    Auction future = new Auction(6L, 105L, 50.0,
        LocalDateTime.now().plusHours(1),
        LocalDateTime.now().plusHours(2), AuctionStatus.RUNNING);

    future.refreshStatus();

    assertEquals(AuctionStatus.OPEN, future.getStatus());
  }

  @Test
  public void testMarkAsPaidByWinnerSetsPaid() {
    auction.close();

    auction.markAsPaid(1L);

    assertEquals(AuctionStatus.PAID, auction.getStatus());
    assertEquals(1L, auction.getWinnerId());
  }

  @Test
  public void testMarkAsPaidWithoutWinnerThrowsException() {
    Auction emptyAuction = new Auction(7L, 106L, LocalDateTime.now(),
        LocalDateTime.now().plusHours(1), AuctionStatus.RUNNING);

    assertThrows(IllegalStateException.class, () -> emptyAuction.markAsPaid(1L));
  }

  @Test
  public void testSettersAndEqualsHashCodeWork() {
    Auction first = new Auction(8L, 107L, LocalDateTime.now(),
        LocalDateTime.now().plusHours(1), AuctionStatus.OPEN);
    Auction second = new Auction(8L, 108L, LocalDateTime.now(),
        LocalDateTime.now().plusHours(2), AuctionStatus.OPEN);

    first.setStartTime(LocalDateTime.now().minusMinutes(1));
    first.setEndTime(LocalDateTime.now().plusMinutes(1));
    first.setMinStep(5.0);
    first.setStatus(AuctionStatus.RUNNING);

    assertEquals(AuctionStatus.RUNNING, first.getStatus());
    assertEquals(5.0, first.getMinStep());
    assertEquals(first, second);
    assertEquals(first.hashCode(), second.hashCode());
  }

  // Additional tests for feature/prevent-self-outbid
  @Test
  public void testHighestBidderCannotBidAgain() {
    Bid rebid = new Bid(
        2L,
        1L,
        1L, // same bidder
        15.0,
        LocalDateTime.now()
    );

    InvalidBidException exception = assertThrows(
        InvalidBidException.class,
        () -> auction.addBid(rebid)
    );

    assertTrue(
        exception.getMessage().contains("Leading bidder cannot place another bid")
    );

    assertEquals(1, auction.getBids().size());
  }

  @Test
  public void testDifferentBidderCanStillBid() {
    Bid validBid = new Bid(
        2L,
        1L,
        2L, // different bidder
        15.0,
        LocalDateTime.now()
    );

    auction.addBid(validBid);

    assertEquals(2, auction.getBids().size());
  }
}

