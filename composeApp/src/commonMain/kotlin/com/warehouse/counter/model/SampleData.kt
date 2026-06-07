package com.warehouse.counter.model

import com.warehouse.counter.warehouse.WarehouseImpl

object SampleData {
    fun buildWarehouse(): WarehouseImpl {
        val warehouse = WarehouseImpl("Central Distribution Center")
        listOf(
            NonPerishableItem("Steel Bolts M8", 1001, "Box of 500 galvanized bolts", 240, "Aisle A-1"),
            NonPerishableItem("Cardboard Boxes", 1002, "Medium shipping boxes", 4, "Aisle A-2"),
            PerishableItem("Whole Milk 1L", 1003, "Dairy, refrigerated", 18, "Cold Room C-1", shelfLifeDays = 6),
            PerishableItem("Fresh Strawberries", 1004, "250g punnets", 9, "Cold Room C-2", shelfLifeDays = 2),
            HazardousItem("Industrial Solvent", 1005, "20L drum", 7, "Hazmat Bay H-1", hazardClass = "Flammable"),
            HazardousItem("Lithium Battery Pack", 1006, "Spare warehouse robot cells", 2, "Hazmat Bay H-2", hazardClass = "Class 9"),
            InventoryItem("Packing Tape", 1007, "Clear 48mm", 35, "Aisle A-3"),
            NonInventoryItem("Forklift FL-12", 2001, "Shared warehouse equipment", "Dock D-1"),
            NonInventoryItem("Safety Signage Kit", 2002, "Reusable floor signage", "Storage S-1")
        ).forEach(warehouse::addItem)
        return warehouse
    }
}
