package com.auction.server.service;

public interface AuctionObserver {
  /**
   * Invoked whenever a bid is placed successfully.
   * Observers (e.g., client handlers) implement this to push real-time updates.
   */
  void onBidPlaced(Long auctionId, Long bidderId, double newPrice);

  void onAutoBidOutbid(Long auctionId, Long userId, double currentPrice, boolean isLeader);

  /**
   * Extended overload of {@code onAutoBidOutbid} including the next required bid amount and previous max amount.
   */
  default void onAutoBidOutbid(Long auctionId, Long userId, double currentPrice,
                               double nextBidAmount, double maxAmount, boolean isLeader) {
    // Delegate to the 5-parameter overload for backward compatibility
    onAutoBidOutbid(auctionId, userId, currentPrice, nextBidAmount, isLeader);
  }

  /**
   * Extended overload including the next required bid amount (kept for backward compatibility).
   */
  default void onAutoBidOutbid(Long auctionId, Long userId, double currentPrice,
                               double nextBidAmount, boolean isLeader) {
    onAutoBidOutbid(auctionId, userId, currentPrice, isLeader);
  }

  /**
   * Invoked when an auction undergoes a general lifecycle change
   * such as creation, update, deletion, or status transition.
   */
  void onAuctionUpdated(Long auctionId, String eventType);

  /**
   * Checks whether this observer is currently watching the given auction.
   */
  boolean isWatching(Long auctionId);

  /**
   * Returns the ID of the connected user (for targeted notifications).
   */
  Long getUserId();

  /**
   * Sends a direct notification to this client (with an optional force-logout flag).
   */
  void onNotification(String title, String message, boolean forceLogout);
}
