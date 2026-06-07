package com.warehouse.counter.model

enum class ItemCategory(
    val label: String,
    val requiresSpecialHandling: Boolean,
    val defaultLowStockThreshold: Int
) {
    GENERAL("General", false, 5),
    PERISHABLE("Perishable", true, 10),
    NON_PERISHABLE("Non-Perishable", false, 5),
    HAZARDOUS("Hazardous", true, 3);

    companion object {
        val handlingCategories: List<ItemCategory>
            get() = entries.filter { it.requiresSpecialHandling }

        fun fromLabel(label: String): ItemCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) }
                ?: throw IllegalArgumentException("Unknown item category: '$label'")

        fun fromLabelOrDefault(label: String?, fallback: ItemCategory = GENERAL): ItemCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: fallback
    }
}
