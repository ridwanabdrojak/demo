-- This file will be automatically executed when Spring Boot starts

-- Insert Items
INSERT INTO item (name, price) VALUES ('Pen', 5);
INSERT INTO item (name, price) VALUES ('Book', 10);
INSERT INTO item (name, price) VALUES ('Bag', 30);
INSERT INTO item (name, price) VALUES ('Pencil', 3);
INSERT INTO item (name, price) VALUES ('Shoe', 45);
INSERT INTO item (name, price) VALUES ('Box', 5);
INSERT INTO item (name, price) VALUES ('Cap', 25);

-- Insert Inventory
INSERT INTO inventory (item_id, qty, type) VALUES (1, 5, 'T');
INSERT INTO inventory (item_id, qty, type) VALUES (2, 10, 'T');
INSERT INTO inventory (item_id, qty, type) VALUES (3, 30, 'T');
INSERT INTO inventory (item_id, qty, type) VALUES (4, 3, 'T');
INSERT INTO inventory (item_id, qty, type) VALUES (5, 45, 'T');
INSERT INTO inventory (item_id, qty, type) VALUES (6, 5, 'T');
INSERT INTO inventory (item_id, qty, type) VALUES (7, 25, 'T');
INSERT INTO inventory (item_id, qty, type) VALUES (4, 7, 'T');
INSERT INTO inventory (item_id, qty, type) VALUES (5, 10, 'W');

-- Insert Orders
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O1', 1, 2, 5);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O2', 2, 3, 10);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O3', 5, 4, 45);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O4', 4, 1, 2);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O5', 5, 2, 45);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O6', 6, 3, 5);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O7', 1, 5, 5);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O8', 2, 4, 10);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O9', 3, 2, 30);
INSERT INTO orders (order_no, item_id, qty, price) VALUES ('O10', 4, 3, 3);