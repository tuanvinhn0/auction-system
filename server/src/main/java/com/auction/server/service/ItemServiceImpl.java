package com.auction.server.service;

import com.auction.exception.ValidationException;
import com.auction.server.factory.ArtCreator;
import com.auction.server.factory.ElectronicsCreator;
import com.auction.server.factory.ItemCreator;
import com.auction.server.factory.VehicleCreator;
import com.auction.model.Item;
import com.auction.server.manager.AuctionManager;
import com.auction.server.repository.ItemRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import com.auction.server.validator.ItemValidator;

public class ItemServiceImpl implements ItemService {

  // 1. Repository for persistence
  private final ItemRepository repo;

  // 2. Thread-safe in-memory storage
  private final Map<Long, Item> items;

  public ItemServiceImpl(ItemRepository repo) {
    this.repo = repo;

    // Load items from the .dat file into memory on startup
    Map<Long, Item> loadedItems = new ConcurrentHashMap<>(repo.load());

    int removedCount = (int) loadedItems.values().stream()
        .filter(item -> item == null || item.getOwnerId() == null)
        .count();

    if (removedCount > 0) {
      loadedItems.entrySet().removeIf(entry -> entry.getValue() == null
          || entry.getValue().getOwnerId() == null);
      System.out.println("[Warning] Removed " + removedCount + " legacy items without ownerId");
      repo.save(loadedItems.values());
    }

    this.items = loadedItems;
  }

  @Override
  public synchronized Item addItem(String type, String name, String description,
                                   double startingPrice, Long ownerId) {
    // --- STEP 1: INPUT VALIDATION ---
    ItemValidator.validateAddItem(type, name, description, startingPrice);
    if (ownerId == null) {
      throw new ValidationException("Owner id cannot be null");
    }

    // --- STEP 2: GENERATE NEW ID ---
    // Generate the next sequential ID from in-memory keys
    long newId = items.isEmpty() ? 1L : Collections.max(items.keySet()) + 1L;

    // --- STEP 3: CREATE ITEM VIA FACTORY METHOD PATTERN ---
    // Instantiate the matching Concrete Creator, then invoke createItem()
    ItemCreator creator;
    switch (type.toUpperCase()) {
      case "ART":
        creator = new ArtCreator(newId, name, description, startingPrice, "", 0, ownerId);
        break;
      case "ELECTRONICS":
        creator = new ElectronicsCreator(newId, name, description, startingPrice, ownerId);
        break;
      case "VEHICLE":
        creator = new VehicleCreator(newId, name, description, startingPrice, 0, "", ownerId);
        break;
      default:
        throw new ValidationException("Invalid item type: " + type);
    }
    Item newItem = creator.createItem();

    // --- STEP 4: STORE IN MEMORY AND PERSIST TO .dat FILE ---
    items.put(newId, newItem);
    repo.save(items.values());

    return newItem;
  }

  @Override
  public Optional<Item> getItemById(Long id) {
    if (id == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(items.get(id));
  }

  @Override
  public synchronized List<Item> getAllItems() {
    // Return a defensive copy to protect internal state
    return new ArrayList<>(items.values());
  }

  @Override
  public synchronized List<Item> getItemsByOwnerId(Long ownerId) {
    if (ownerId == null) {
      return List.of();
    }

    return items.values().stream()
        .filter(item -> ownerId.equals(item.getOwnerId()))
        .toList();
  }

  @Override
  public synchronized void deleteItem(Long id) {
    ItemValidator.validateDelete(id);

    if (AuctionManager.getInstance().getAllAuctions().stream()
        .anyMatch(auction -> id.equals(auction.getItemId()))) {
      throw new ValidationException("Cannot delete item with existing auction");
    }

    Item removed = items.remove(id);

    if (removed == null) {
      throw new ValidationException("Item not found");
    }

    repo.save(items.values());
  }

  @Override
  public synchronized void deleteItemForOwner(Long id, Long ownerId) {
    Item item = items.get(id);
    if (item == null) {
      throw new ValidationException("Item not found");
    }
    if (ownerId == null || !ownerId.equals(item.getOwnerId())) {
      throw new ValidationException("Unauthorized: item does not belong to seller");
    }
    deleteItem(id);
  }

  @Override
  public synchronized void updateItem(Long id, Item updatedItem) {
    ItemValidator.validateUpdate(id, updatedItem);

    if (AuctionManager.getInstance().getAllAuctions().stream()
        .anyMatch(auction -> id.equals(auction.getItemId()))) {
      throw new ValidationException("Cannot update item with existing auction");
    }

    Item old = items.replace(id, updatedItem);

    if (old == null) {
      throw new ValidationException("Item not found");
    }

    repo.save(items.values());
  }

  @Override
  public synchronized void updateItemForOwner(Long id, Item updatedItem, Long ownerId) {
    Item old = items.get(id);
    if (old == null) {
      throw new ValidationException("Item not found");
    }
    if (ownerId == null || !ownerId.equals(old.getOwnerId())) {
      throw new ValidationException("Unauthorized: item does not belong to seller");
    }
    if (!ownerId.equals(updatedItem.getOwnerId())) {
      throw new ValidationException("Item owner cannot be changed");
    }
    updateItem(id, updatedItem);
  }
}
