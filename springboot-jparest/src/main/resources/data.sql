-- Mock product data. Runs on every startup, but inserts only when the table is empty.
INSERT INTO products (name, price)
SELECT v.name, v.price
FROM (VALUES
    ('iPhone 16',                 999.00),
    ('Samsung Galaxy S25',        899.99),
    ('Google Pixel 9',            799.00),
    ('OnePlus 13',                749.50),
    ('Apple AirPods Pro 2',       249.00),
    ('Sony WH-1000XM5',           379.99),
    ('Vodafone Pocket WiFi 5G',   149.90),
    ('Apple Watch Series 10',     429.00),
    ('Samsung Galaxy Tab S10',    699.00),
    ('Anker 65W USB-C Charger',    39.99),
    ('Belkin MagSafe Car Mount',   29.95),
    ('Spigen Phone Case',          19.99)
) AS v(name, price)
WHERE NOT EXISTS (SELECT 1 FROM products);
