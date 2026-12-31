package com.auction.server.validator;

import com.auction.exception.ValidationException;
import com.auction.model.Item;

public final class ItemValidator {

    private ItemValidator() {
    }

    public static void validateAddItem(String type,
                                       String name,
                                       String description,
                                       double startingPrice) {

        validateType(type);
        validateName(name);
        validateStartingPrice(startingPrice);

        if (description == null || description.isBlank()) {
            throw new ValidationException(
                "Description must not be blank"
            );
        }
    }

    public static void validateUpdate(Long id, Item item) {

        if (id == null) {
            throw new ValidationException(
                "Id must not be null"
            );
        }

        if (item == null) {
            throw new ValidationException(
                "Item must not be null"
            );
        }

        if (!id.equals(item.getId())) {
            throw new ValidationException(
                "Item ID mismatch"
            );
        }

        validateName(item.getName());
        validateStartingPrice(item.getStartingPrice());
    }

    public static void validateDelete(Long id) {
        if (id == null) {
            throw new ValidationException(
                "Id must not be null"
            );
        }
    }

    public static void validateType(String type) {

        if (type == null || type.isBlank()) {
            throw new ValidationException(
                "Item category is required"
            );
        }

        switch (type.toUpperCase()) {
            case "ART":
            case "ELECTRONICS":
            case "VEHICLE":
                break;

            default:
                throw new ValidationException(
                    "Invalid item type: " + type
                );
        }
    }

    public static void validateName(String name) {

        if (name == null || name.isBlank()) {
            throw new ValidationException(
                "Item name cannot be empty"
            );
        }
    }

    public static void validateStartingPrice(double price) {

        if (price <= 0) {
            throw new ValidationException(
                "Starting price must be greater than 0"
            );
        }
    }
}
