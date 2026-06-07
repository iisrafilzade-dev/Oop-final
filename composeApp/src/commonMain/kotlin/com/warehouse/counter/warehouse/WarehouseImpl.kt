package com.warehouse.counter.warehouse

import com.warehouse.counter.exceptions.DuplicateItemException
import com.warehouse.counter.exceptions.ItemNotFoundException
import com.warehouse.counter.exceptions.NotInventoryItemException
import com.warehouse.counter.model.InventoryItem
import com.warehouse.counter.model.Item
import com.warehouse.counter.model.ItemCategory
import com.warehouse.counter.model.Located

class WarehouseImpl(val name: String) : Warehouse {

    private val items: MutableMap<Int, Item> = linkedMapOf()

    override fun addItem(item: Item) {
        if (items.containsKey(item.getItemNumber())) {
            throw DuplicateItemException(item.getItemNumber())
        }
        items[item.getItemNumber()] = item
        Item.rememberNumber(item.getItemNumber())
    }

    override fun removeItem(itemNumber: Int): Item =
        items.remove(itemNumber) ?: throw ItemNotFoundException(itemNumber)

    override fun updateQuantity(itemNumber: Int, newQuantity: Int) {
        val item = items[itemNumber] ?: throw ItemNotFoundException(itemNumber)
        if (item !is InventoryItem) throw NotInventoryItemException(itemNumber)
        item.setQuantity(newQuantity)
    }

    fun getItem(itemNumber: Int): Item =
        items[itemNumber] ?: throw ItemNotFoundException(itemNumber)

    fun allItems(): List<Item> = items.values.toList()

    fun inventoryItems(): List<InventoryItem> = items.values.filterIsInstance<InventoryItem>()

    fun searchByName(query: String): List<Item> {
        val needle = query.trim()
        if (needle.isEmpty()) return allItems()
        return items.values.filter { it.getItemName().contains(needle, ignoreCase = true) }
    }

    fun searchByLocation(query: String): List<Item> {
        val needle = query.trim()
        return items.values.filter { locationOf(it).contains(needle, ignoreCase = true) }
    }

    fun filterByCategory(category: ItemCategory): List<Item> =
        items.values.filter { it.category == category }

    fun totalUnits(): Int = inventoryItems().sumOf { it.getQuantity() }

    fun unitsByCategory(): Map<ItemCategory, Int> =
        inventoryItems().groupBy { it.category }.mapValues { entry -> entry.value.sumOf { it.getQuantity() } }

    fun itemsByLocation(): Map<String, List<Item>> =
        items.values.groupBy { locationOf(it) }

    fun lowStockItems(): List<InventoryItem> = inventoryItems().filter { it.isLowStock() }

    fun buildReport(): InventoryReport = InventoryReport(
        warehouseName = name,
        totalItems = items.size,
        trackedItems = inventoryItems().size,
        totalUnits = totalUnits(),
        unitsByCategory = unitsByCategory(),
        lowStock = lowStockItems()
    )

    private fun locationOf(item: Item): String = when (item) {
        is Located -> item.getLocation()
        else -> "UNASSIGNED"
    }
}

data class InventoryReport(
    val warehouseName: String,
    val totalItems: Int,
    val trackedItems: Int,
    val totalUnits: Int,
    val unitsByCategory: Map<ItemCategory, Int>,
    val lowStock: List<InventoryItem>
)
