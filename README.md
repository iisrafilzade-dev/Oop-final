Title: Warehouse Counter App
Structure:

Warehouse Counter App Assignment
You are tasked with building a Warehouse Counter app that allows warehouse workers to keep track of inventory levels. Your app should be built using Object-Oriented Programming (OOP) principles, including the use of classes, abstract classes, interfaces, inheritance, encapsulation, and polymorphism.
Requirements
Your app should meet the following requirements:
The app should have an abstract class Item that represents an item in the warehouse. It should have the following attributes:
item_name: the name of the item (string)
item_number: the unique identification number of the item (int)
item_description: a brief description of the item (string)
The app should have a concrete class InventoryItem that represents an item in the warehouse's inventory. It should inherit from Item and have the following additional attributes:
quantity: the number of units of the item currently in inventory (int)
location: the location of the item in the warehouse (string)
The app should have a concrete class NonInventoryItem that represents an item in the warehouse that is not tracked in inventory. It should also inherit from Item and have the following additional attribute:
location: the location of the item in the warehouse (string)
The app should have an interface Warehouse that represents a warehouse. It should have the following methods:
add_item(): adds an item to the warehouse's inventory or non-inventory.
remove_item(): removes an item from the warehouse's inventory or non-inventory.
update_quantity(): updates the quantity of an item in the warehouse's inventory.
The app should use encapsulation to ensure that the attributes of each class are protected and can only be accessed through getter and setter methods.
The app should use polymorphism to allow for different types of items in the warehouse and to allow for different types of inventory management (e.g. FIFO, LIFO, etc.).

If you finish the above requirements add additional features to your app. Here are some ideas:
Add a feature that allows users to search for items in the warehouse by name or location.
Create additional subclasses of InventoryItem for different types of items (e.g. perishable, non-perishable, hazardous, etc.).
Implement a feature that allows users to generate reports on inventory levels, item locations, and other metrics.
Create a graphical user interface (GUI) for your app that makes it more user-friendly.
