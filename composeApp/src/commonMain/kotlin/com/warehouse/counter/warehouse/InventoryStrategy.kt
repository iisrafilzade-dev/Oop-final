package com.warehouse.counter.warehouse

import com.warehouse.counter.exceptions.EmptyInventoryException
import com.warehouse.counter.model.InventoryItem

interface InventoryStrategy {
    val displayName: String
    fun selectNextToPick(stock: List<InventoryItem>): InventoryItem
}

class FifoStrategy : InventoryStrategy {
    override val displayName: String = "FIFO (First In, First Out)"

    override fun selectNextToPick(stock: List<InventoryItem>): InventoryItem =
        stock.firstOrNull { it.getQuantity() > 0 }
            ?: throw EmptyInventoryException("no stock available to pick (FIFO)")
}

class LifoStrategy : InventoryStrategy {
    override val displayName: String = "LIFO (Last In, First Out)"

    override fun selectNextToPick(stock: List<InventoryItem>): InventoryItem =
        stock.lastOrNull { it.getQuantity() > 0 }
            ?: throw EmptyInventoryException("no stock available to pick (LIFO)")
}

class PriorityStrategy : InventoryStrategy {
    override val displayName: String = "Priority (highest restock priority first)"

    override fun selectNextToPick(stock: List<InventoryItem>): InventoryItem =
        stock.filter { it.getQuantity() > 0 }
            .maxByOrNull { it.restockPriority() }
            ?: throw EmptyInventoryException("no stock available to pick (Priority)")
}

enum class StrategyType(val label: String) {
    FIFO("FIFO"),
    LIFO("LIFO"),
    PRIORITY("Priority");

    companion object {
        fun create(type: StrategyType): InventoryStrategy = when (type) {
            FIFO -> FifoStrategy()
            LIFO -> LifoStrategy()
            PRIORITY -> PriorityStrategy()
        }

        fun fromLabel(label: String): StrategyType =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) }
                ?: throw IllegalArgumentException("Unknown strategy: '$label'")
    }
}
