package com.warehouse.counter.warehouse

import com.warehouse.counter.model.Item

interface Warehouse {
    fun addItem(item: Item)
    fun removeItem(itemNumber: Int): Item
    fun updateQuantity(itemNumber: Int, newQuantity: Int)
}
