package com.warehouse.counter.model

import com.warehouse.counter.exceptions.InvalidItemException
import com.warehouse.counter.exceptions.InvalidQuantityException

open class InventoryItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    quantity: Int,
    location: String
) : Item(itemName, itemNumber, itemDescription), Located {

    private var _quantity: Int = validateQuantity(quantity)
    private var _location: String = validateLocation(location)

    fun getQuantity(): Int = _quantity

    fun setQuantity(value: Int) {
        _quantity = validateQuantity(value)
    }

    override fun getLocation(): String = _location

    override fun setLocation(value: String) {
        _location = validateLocation(value)
    }

    override val category: ItemCategory
        get() = ItemCategory.NON_PERISHABLE

    override fun itemType(): String = "Inventory Item"

    override fun isTracked(): Boolean = true

    open fun isLowStock(): Boolean = _quantity <= category.defaultLowStockThreshold

    override fun summary(): String =
        "${getItemName()} (#${getItemNumber()}) - ${itemType()}: ${_quantity} units @ ${_location}"

    private fun validateQuantity(value: Int): Int {
        if (value < 0) throw InvalidQuantityException(value)
        return value
    }

    private fun validateLocation(value: String): String {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) throw InvalidItemException("location cannot be blank")
        return trimmed
    }
}

class PerishableItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    quantity: Int,
    location: String,
    val shelfLifeDays: Int
) : InventoryItem(itemName, itemNumber, itemDescription, quantity, location) {

    override val category: ItemCategory
        get() = ItemCategory.PERISHABLE

    override fun itemType(): String = "Perishable"

    override fun restockPriority(): Int = 3

    override fun isLowStock(): Boolean =
        getQuantity() <= category.defaultLowStockThreshold || shelfLifeDays <= 3

    override fun summary(): String =
        "${getItemName()} (#${getItemNumber()}) - Perishable: ${getQuantity()} units @ ${getLocation()}, " +
            "shelf life ${shelfLifeDays}d"
}

class NonPerishableItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    quantity: Int,
    location: String
) : InventoryItem(itemName, itemNumber, itemDescription, quantity, location) {

    override val category: ItemCategory
        get() = ItemCategory.NON_PERISHABLE

    override fun itemType(): String = "Non-Perishable"
}

class HazardousItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    quantity: Int,
    location: String,
    val hazardClass: String
) : InventoryItem(itemName, itemNumber, itemDescription, quantity, location) {

    override val category: ItemCategory
        get() = ItemCategory.HAZARDOUS

    override fun itemType(): String = "Hazardous"

    override fun restockPriority(): Int = 2

    override fun summary(): String =
        "${getItemName()} (#${getItemNumber()}) - Hazardous [$hazardClass]: " +
            "${getQuantity()} units @ ${getLocation()}"
}
