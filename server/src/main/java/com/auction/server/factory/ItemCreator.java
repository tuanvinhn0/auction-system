package com.auction.server.factory;

import com.auction.model.Item;

/**
 * Abstract Creator in the Factory Method pattern.
 * Each subclass overrides {@link #createItem()} to instantiate a specific Item type.
 */
public abstract class ItemCreator {

  /**
   * Factory Method to be implemented by subclasses.
   */
  public abstract Item createItem();
}
