package com.warehouse.counter.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.warehouse.counter.exceptions.WarehouseException
import com.warehouse.counter.model.HazardousItem
import com.warehouse.counter.model.InventoryItem
import com.warehouse.counter.model.Item
import com.warehouse.counter.model.ItemCategory
import com.warehouse.counter.model.Located
import com.warehouse.counter.model.NonInventoryItem
import com.warehouse.counter.model.NonPerishableItem
import com.warehouse.counter.model.PerishableItem
import com.warehouse.counter.model.SampleData
import com.warehouse.counter.warehouse.StrategyType
import com.warehouse.counter.warehouse.WarehouseImpl

@Composable
fun App() {
    MaterialTheme {
        val warehouse = remember { SampleData.buildWarehouse() }
        var revision by remember { mutableStateOf(0) }
        var query by remember { mutableStateOf("") }
        var categoryFilter by remember { mutableStateOf<ItemCategory?>(null) }
        var selectedNumber by remember { mutableStateOf<Int?>(null) }
        var banner by remember { mutableStateOf<Banner?>(null) }
        var showAddDialog by remember { mutableStateOf(false) }

        fun bumpAndClear() {
            revision += 1
            banner = null
        }

        fun runGuarded(action: () -> Unit) {
            try {
                action()
                bumpAndClear()
            } catch (e: WarehouseException) {
                banner = Banner(e.message ?: "Operation failed", isError = true)
            } catch (e: IllegalArgumentException) {
                banner = Banner(e.message ?: "Invalid input", isError = true)
            }
        }

        val visibleItems = remember(revision, query, categoryFilter) {
            warehouse.searchByName(query)
                .filter { categoryFilter == null || it.category == categoryFilter }
        }
        val report = remember(revision) { warehouse.buildReport() }

        Scaffold { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)
            ) {
                Header(warehouse)
                Spacer(Modifier.height(16.dp))
                banner?.let { BannerBar(it) { banner = null } }
                if (banner != null) Spacer(Modifier.height(12.dp))
                Controls(
                    query = query,
                    onQuery = { query = it },
                    categoryFilter = categoryFilter,
                    onCategory = { categoryFilter = it },
                    onAdd = { showAddDialog = true }
                )
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1.6f).fillMaxSize()) {
                        ItemList(
                            items = visibleItems,
                            selectedNumber = selectedNumber,
                            onSelect = { selectedNumber = it }
                        )
                    }
                    Spacer(Modifier.width(20.dp))
                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        SidePanel(
                            warehouse = warehouse,
                            report = report,
                            selected = selectedNumber?.let { runCatching { warehouse.getItem(it) }.getOrNull() },
                            onUpdateQuantity = { number, qty -> runGuarded { warehouse.updateQuantity(number, qty) } },
                            onRemove = { number ->
                                runGuarded { warehouse.removeItem(number) }
                                selectedNumber = null
                            },
                            onPickResult = { msg -> banner = Banner(msg, isError = false) }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddItemDialog(
                suggestedNumber = com.warehouse.counter.model.Item.nextItemNumber(),
                onDismiss = { showAddDialog = false },
                onConfirm = { item ->
                    runGuarded { warehouse.addItem(item) }
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
private fun Header(warehouse: WarehouseImpl) {
    Column {
        Text("Warehouse Counter", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(warehouse.name, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Controls(
    query: String,
    onQuery: (String) -> Unit,
    categoryFilter: ItemCategory?,
    onCategory: (ItemCategory?) -> Unit,
    onAdd: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            label = { Text("Search by name") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        CategoryDropdown(categoryFilter, onCategory)
        Spacer(Modifier.width(12.dp))
        Button(onClick = onAdd) { Text("Add Item") }
    }
}

@Composable
private fun CategoryDropdown(selected: ItemCategory?, onSelect: (ItemCategory?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(selected?.label ?: "All categories")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("All categories") }, onClick = {
                onSelect(null); expanded = false
            })
            ItemCategory.entries.forEach { category ->
                DropdownMenuItem(text = { Text(category.label) }, onClick = {
                    onSelect(category); expanded = false
                })
            }
        }
    }
}

@Composable
private fun ItemList(items: List<Item>, selectedNumber: Int?, onSelect: (Int) -> Unit) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No items match the current filter.", color = Color.Gray)
        }
        return
    }
    LazyColumn {
        items(items, key = { it.getItemNumber() }) { item ->
            ItemRow(item, item.getItemNumber() == selectedNumber) { onSelect(item.getItemNumber()) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ItemRow(item: Item, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryBadge(item.category)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.getItemName(), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(item.summary(), fontSize = 12.sp, color = Color.Gray)
            }
            if (item is InventoryItem && item.isLowStock()) {
                Text("LOW", color = Color(0xFFB00020), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CategoryBadge(category: ItemCategory) {
    val color = when (category) {
        ItemCategory.PERISHABLE -> Color(0xFF2E7D32)
        ItemCategory.HAZARDOUS -> Color(0xFFC62828)
        ItemCategory.NON_PERISHABLE -> Color(0xFF1565C0)
        ItemCategory.GENERAL -> Color(0xFF616161)
    }
    Box(
        modifier = Modifier
            .background(color, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(category.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SidePanel(
    warehouse: WarehouseImpl,
    report: com.warehouse.counter.warehouse.InventoryReport,
    selected: Item?,
    onUpdateQuantity: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit,
    onPickResult: (String) -> Unit
) {
    LazyColumn {
        item {
            if (selected != null) {
                SelectedItemCard(selected, onUpdateQuantity, onRemove)
                Spacer(Modifier.height(16.dp))
            }
            ReportCard(report)
            Spacer(Modifier.height(16.dp))
            StrategyCard(warehouse, onPickResult)
        }
    }
}

@Composable
private fun SelectedItemCard(
    item: Item,
    onUpdateQuantity: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Selected Item", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Text(item.summary(), fontSize = 13.sp)
            Text("Type: ${item.itemType()}", fontSize = 12.sp, color = Color.Gray)
            Text("Restock priority: ${item.restockPriority()}", fontSize = 12.sp, color = Color.Gray)
            if (item is Located) {
                Text("Location: ${item.getLocation()}", fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(Modifier.height(12.dp))
            if (item is InventoryItem) {
                var qtyText by remember(item.getItemNumber()) { mutableStateOf(item.getQuantity().toString()) }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit) },
                    label = { Text("New quantity") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onUpdateQuantity(item.getItemNumber(), qtyText.toIntOrNull() ?: 0) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Update Quantity") }
            } else {
                Text("This item is not tracked in inventory.", fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onRemove(item.getItemNumber()) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Remove Item") }
        }
    }
}

@Composable
private fun ReportCard(report: com.warehouse.counter.warehouse.InventoryReport) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Inventory Report", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            ReportRow("Total items", report.totalItems.toString())
            ReportRow("Tracked items", report.trackedItems.toString())
            ReportRow("Total units", report.totalUnits.toString())
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text("Units by category", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            report.unitsByCategory.forEach { (category, units) ->
                ReportRow(category.label, units.toString())
            }
            if (report.lowStock.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text("Low stock", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFFB00020))
                Spacer(Modifier.height(4.dp))
                report.lowStock.forEach { item ->
                    Text("- ${item.getItemName()} (${item.getQuantity()})", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StrategyCard(warehouse: WarehouseImpl, onResult: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Picking Strategy", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Text("Pick the next unit using a polymorphic strategy.", fontSize = 12.sp, color = Color.Gray)
            Spacer(Modifier.height(10.dp))
            StrategyType.entries.forEach { type ->
                OutlinedButton(
                    onClick = {
                        val strategy = StrategyType.create(type)
                        val result = runCatching { strategy.selectNextToPick(warehouse.inventoryItems()) }
                        onResult(
                            result.fold(
                                onSuccess = { "${strategy.displayName} -> ${it.getItemName()} (#${it.getItemNumber()})" },
                                onFailure = { it.message ?: "Nothing to pick" }
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(type.label) }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddItemDialog(
    suggestedNumber: Int,
    onDismiss: () -> Unit,
    onConfirm: (Item) -> Unit
) {
    var typeChoice by remember { mutableStateOf(AddType.NON_PERISHABLE) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("0") }
    var location by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Item (#$suggestedNumber)") },
        text = {
            Column {
                AddTypeDropdown(typeChoice) { typeChoice = it }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(location, { location = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (typeChoice != AddType.NON_INVENTORY) {
                    OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit) }, label = { Text("Quantity") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (typeChoice == AddType.PERISHABLE) {
                    OutlinedTextField(extra, { extra = it.filter(Char::isDigit) }, label = { Text("Shelf life (days)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (typeChoice == AddType.HAZARDOUS) {
                    OutlinedTextField(extra, { extra = it }, label = { Text("Hazard class") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                localError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFFB00020), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val result = runCatching {
                    buildItem(typeChoice, name, suggestedNumber, description, quantity.toIntOrNull() ?: 0, location, extra)
                }
                result.fold(
                    onSuccess = onConfirm,
                    onFailure = { localError = it.message }
                )
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddTypeDropdown(selected: AddType, onSelect: (AddType) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text(selected.label) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AddType.entries.forEach { type ->
                DropdownMenuItem(text = { Text(type.label) }, onClick = { onSelect(type); expanded = false })
            }
        }
    }
}

private enum class AddType(val label: String) {
    NON_PERISHABLE("Non-Perishable"),
    PERISHABLE("Perishable"),
    HAZARDOUS("Hazardous"),
    NON_INVENTORY("Non-Inventory")
}

private fun buildItem(
    type: AddType,
    name: String,
    number: Int,
    description: String,
    quantity: Int,
    location: String,
    extra: String
): Item = when (type) {
    AddType.NON_PERISHABLE -> NonPerishableItem(name, number, description, quantity, location)
    AddType.PERISHABLE -> PerishableItem(name, number, description, quantity, location, extra.toIntOrNull() ?: 7)
    AddType.HAZARDOUS -> HazardousItem(name, number, description, quantity, location, extra.ifBlank { "Unclassified" })
    AddType.NON_INVENTORY -> NonInventoryItem(name, number, description, location)
}

private data class Banner(val message: String, val isError: Boolean)

@Composable
private fun BannerBar(banner: Banner, onClose: () -> Unit) {
    Surface(
        color = if (banner.isError) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, if (banner.isError) Color(0xFFB00020) else Color(0xFF2E7D32), RoundedCornerShape(8.dp))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(banner.message, fontSize = 13.sp, color = if (banner.isError) Color(0xFFB00020) else Color(0xFF1B5E20))
            TextButton(onClick = onClose) { Text("Dismiss") }
        }
    }
}
