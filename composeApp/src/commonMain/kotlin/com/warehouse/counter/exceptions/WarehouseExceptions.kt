package com.warehouse.counter.exceptions

sealed class WarehouseException(message: String) : Exception(message)

class ItemNotFoundException(itemNumber: Int) :
    WarehouseException("No item found with number $itemNumber.")

class DuplicateItemException(itemNumber: Int) :
    WarehouseException("An item with number $itemNumber already exists.")

class InvalidItemException(reason: String) :
    WarehouseException("Invalid item: $reason")

class InvalidQuantityException(quantity: Int) :
    WarehouseException("Quantity must be zero or positive, but was $quantity.")

class NotInventoryItemException(itemNumber: Int) :
    WarehouseException("Item $itemNumber is not tracked in inventory and has no quantity.")

class EmptyInventoryException(reason: String) :
    WarehouseException("Inventory operation failed: $reason")
