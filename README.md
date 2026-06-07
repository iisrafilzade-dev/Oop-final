# Warehouse Counter

A desktop **Warehouse Counter** application that lets warehouse workers track inventory
levels. It is written in **Kotlin** with **Compose Multiplatform** and runs as a native
**Windows** desktop app.

The project is built around Object-Oriented Programming principles: abstract classes,
interfaces, inheritance, encapsulation, and polymorphism.

---

## Table of contents

- [What the app does](#what-the-app-does)
- [Screenshots / UI overview](#screenshots--ui-overview)
- [Architecture](#architecture)
- [How each OOP concept is used](#how-each-oop-concept-is-used)
- [Project structure](#project-structure)
- [Requirements](#requirements)
- [How to run](#how-to-run)
- [How to build a Windows installer](#how-to-build-a-windows-installer)
- [Extra features](#extra-features)

---

## What the app does

- Keeps a live list of warehouse items.
- Distinguishes between **inventory items** (counted, e.g. bolts, milk) and
  **non-inventory items** (not counted, e.g. a forklift).
- Supports specialised item types: **Perishable**, **Non-Perishable**, and **Hazardous**.
- Lets you **add**, **remove**, and **update the quantity** of items.
- **Searches** items by name and **filters** by category.
- Generates a live **inventory report** (totals, units per category, low-stock alerts).
- Picks the next unit to ship using a swappable **strategy** (FIFO, LIFO, or Priority),
  demonstrating polymorphic inventory management.
- Validates every input and surfaces clear, friendly **error messages**.

---

## Screenshots / UI overview

The window is split into two columns:

| Left column | Right column |
|-------------|--------------|
| Search bar + category filter + **Add Item** button | **Selected item** panel (update quantity / remove) |
| Scrollable list of item cards with colour-coded category badges and `LOW` flags | **Inventory report** card (totals + low stock) |
| | **Picking strategy** card (FIFO / LIFO / Priority) |

A dismissible banner at the top reports the result of every action (success or error).

---

## Architecture

```
com.warehouse.counter
├── model/                      domain classes (the OOP core)
│   ├── Item.kt                 abstract base class + companion object
│   ├── InventoryItem.kt        InventoryItem + Perishable/NonPerishable/Hazardous
│   ├── NonInventoryItem.kt     items not tracked in inventory
│   ├── Located.kt              interface for anything with a location
│   ├── ItemCategory.kt         enum class + companion object
│   └── SampleData.kt           seed data
├── warehouse/                  warehouse behaviour
│   ├── Warehouse.kt            the Warehouse interface (add/remove/update)
│   ├── WarehouseImpl.kt        implementation + collections + reporting
│   └── InventoryStrategy.kt    FIFO / LIFO / Priority polymorphic strategies + enum
├── exceptions/
│   └── WarehouseExceptions.kt  sealed exception hierarchy
└── ui/
    └── App.kt                  the Compose UI
```

The `commonMain` source set holds all platform-independent code (the model, warehouse,
and UI). The `jvmMain` source set holds the desktop entry point (`main.kt`).

---

## How each OOP concept is used

| Concept | Where | Notes |
|---------|-------|-------|
| **Inheritance** | `Item` → `InventoryItem` → `PerishableItem` / `NonPerishableItem` / `HazardousItem`; `Item` → `NonInventoryItem` | A multi-level class hierarchy. |
| **Abstract class** | `Item` | Cannot be instantiated; declares abstract members (`category`, `itemType()`, `isTracked()`, `summary()`) that subclasses must implement. |
| **Interface** | `Warehouse`, `Located`, `InventoryStrategy` | `Warehouse` defines `addItem` / `removeItem` / `updateQuantity`. `Located` is implemented by every item that has a location. `InventoryStrategy` defines pluggable picking behaviour. |
| **Polymorphism** | `summary()`, `itemType()`, `restockPriority()`, `isLowStock()` are overridden per type; `InventoryStrategy` is chosen at runtime; the UI treats every item through the `Item` / `Located` types | Same call, different behaviour depending on the concrete type. FIFO/LIFO/Priority demonstrate polymorphic *inventory management*. |
| **Encapsulation** | Every field is a `private var` exposed only through getter/setter methods (`getQuantity()` / `setQuantity()`, etc.) | Setters validate input, so objects can never enter an invalid state. |
| **Enum class + companion object** | `ItemCategory` and `StrategyType` are enums, each with a `companion object` factory (`fromLabel`, `create`, …); `Item` has a companion object that generates unique item numbers | |
| **Error handling** | `WarehouseExceptions.kt` defines a `sealed class WarehouseException` with specific subtypes (`ItemNotFoundException`, `DuplicateItemException`, `InvalidQuantityException`, …). The UI wraps operations in `try`/`catch` and shows the message in a banner. | |
| **Collections** | `WarehouseImpl` stores items in a `LinkedHashMap` and uses `filter`, `groupBy`, `mapValues`, `sumOf`, `filterIsInstance`, `maxByOrNull` for searching, filtering, and reporting. | |

---

## Project structure

```
.
├── settings.gradle.kts
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml          version catalog
│   └── wrapper/                     Gradle wrapper
├── gradlew / gradlew.bat
└── composeApp/
    ├── build.gradle.kts
    └── src/
        ├── commonMain/kotlin/...    model, warehouse, exceptions, ui
        └── jvmMain/kotlin/...       desktop main()
```

---

## Requirements

- **JDK 17 or newer** (JDK 25 was used during development).
- No global Gradle install is needed — the **Gradle wrapper** (`gradlew.bat`) is included.
- Internet access on first run (Gradle downloads Kotlin, Compose, and the toolchain).

---

## How to run

From the project root, on Windows:

```powershell
.\gradlew.bat :composeApp:run
```

The first run downloads dependencies and may take a few minutes; later runs are fast.
A desktop window titled **Warehouse Counter** opens with sample data already loaded.

---

## How to build a Windows installer

To produce a native Windows `.msi` / `.exe` installer:

```powershell
.\gradlew.bat :composeApp:packageDistributionForCurrentOS
```

The installer is written to
`composeApp/build/compose/binaries/main/msi/` (or `.../exe/`).

---

## Extra features

Beyond the base assignment, the app also includes:

- **Search by name** and **filter by category** in the toolbar.
- **Specialised subclasses** of `InventoryItem`: perishable, non-perishable, hazardous.
- **Reporting**: live totals, units per category, and a low-stock list.
- **Swappable picking strategies** (FIFO / LIFO / Priority) chosen at runtime.
- A clean **graphical user interface** built with Compose Material 3.
