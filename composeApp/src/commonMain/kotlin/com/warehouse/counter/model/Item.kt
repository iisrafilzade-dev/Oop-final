package com.warehouse.counter.model

import com.warehouse.counter.exceptions.InvalidItemException

abstract class Item(
    itemName: String,
    itemNumber: Int,
    itemDescription: String
) {
    private var _itemName: String = validateName(itemName)
    private var _itemNumber: Int = validateNumber(itemNumber)
    private var _itemDescription: String = itemDescription.trim()

    fun getItemName(): String = _itemName

    fun setItemName(value: String) {
        _itemName = validateName(value)
    }

    fun getItemNumber(): Int = _itemNumber

    fun setItemNumber(value: Int) {
        _itemNumber = validateNumber(value)
    }

    fun getItemDescription(): String = _itemDescription

    fun setItemDescription(value: String) {
        _itemDescription = value.trim()
    }

    abstract val category: ItemCategory

    abstract fun itemType(): String

    abstract fun isTracked(): Boolean

    abstract fun summary(): String

    open fun restockPriority(): Int = if (category.requiresSpecialHandling) 2 else 1

    private fun validateName(value: String): String {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) throw InvalidItemException("name cannot be blank")
        return trimmed
    }

    private fun validateNumber(value: Int): Int {
        if (value <= 0) throw InvalidItemException("number must be a positive integer")
        return value
    }

    companion object {
        private var lastGeneratedNumber: Int = 1000

        fun nextItemNumber(): Int {
            lastGeneratedNumber += 1
            return lastGeneratedNumber
        }

        fun rememberNumber(used: Int) {
            if (used > lastGeneratedNumber) lastGeneratedNumber = used
        }
    }
}
