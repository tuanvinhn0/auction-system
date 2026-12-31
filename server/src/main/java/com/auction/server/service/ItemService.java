package com.auction.server.service;

import com.auction.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemService {
  // Creates and persists a new item
  Item addItem(String type, String name, String description, double startingPrice, Long ownerId);

  // Retrieves an item by ID (wrapped in Optional to avoid nulls)
  Optional<Item> getItemById(Long id);

  // Returns all available items
  List<Item> getAllItems();

  List<Item> getItemsByOwnerId(Long ownerId);

  //Delete one item at a time
  void deleteItem(Long id);

  //Update one item at a time
  void updateItem(Long id, Item updatedItem);

  void updateItemForOwner(Long id, Item updatedItem, Long ownerId);

  void deleteItemForOwner(Long id, Long ownerId);
}
