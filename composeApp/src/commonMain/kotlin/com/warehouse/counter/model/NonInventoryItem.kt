package com.warehouse.counter.model

import com.warehouse.counter.exceptions.InvalidItemException

class NonInventoryItem(
    itemName: String,
    itemNumber: Int,
    itemDescription: String,
    location: String
) : Item(itemName, itemNumber, itemDescription), Located {

    private var _location: String = validateLocation(location)

    override fun getLocation(): String = _location

    override fun setLocation(value: String) {
        _location = validateLocation(value)
    }

    override val category: ItemCategory
        get() = ItemCategory.GENERAL

    override fun itemType(): String = "Non-Inventory Item"

    override fun isTracked(): Boolean = false

    override fun summary(): String =
        "${getItemName()} (#${getItemNumber()}) - ${itemType()} @ ${_location}"

    private fun validateLocation(value: String): String {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) throw InvalidItemException("location cannot be blank")
        return trimmed
    }
}
