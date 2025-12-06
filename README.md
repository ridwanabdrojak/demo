Inventory & Order Management API
Postman Collection Documentation

Base URL:
http://localhost:8080/api


Item API
------------------------------------
POST    /items
Create Item

POST    /items/list
List Items

POST    /items/list/with-stock
List Items with Stock

GET     /items/{id}
Get Item by ID

GET     /items/{id}/with-stock
Get Item by ID with Stock

PUT     /items/{id}
Update Item

DELETE  /items/{id}
Delete Item


Inventory API
------------------------------------
POST    /inventories/list
List Inventory

POST    /inventories/list/type/T
List Inventory (Top Up)

POST    /inventories/list/type/W
List Inventory (Withdrawal)

POST    /inventories/list/item/{itemId}
List Inventory by Item ID

POST    /inventories
Create Inventory

PUT     /inventories/{id}
Update Inventory

DELETE  /inventories/{id}
Delete Inventory


Order API
------------------------------------
POST    /orders/list
List Orders

POST    /orders/list/item/{itemId}
List Orders by Item ID

POST    /orders
Create Order

PUT     /orders/{orderNo}
Update Order

DELETE  /orders/{orderNo}
Delete Order


Additional Notes
------------------------------------
Postman Collection (.postman_collection.json) berada di folder:
src/main/resources/Test.postman_collection.json

SQL Insert sample berada di folder:
src/main/resources/data.sql
