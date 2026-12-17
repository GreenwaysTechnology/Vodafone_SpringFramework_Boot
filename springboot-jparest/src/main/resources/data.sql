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

-- Mock product details (one-to-one with products). Inserts only when the table is empty.
INSERT INTO product_details (product_id, description, manufacturer, warranty_months)
SELECT p.id, v.description, v.manufacturer, v.warranty_months
FROM (VALUES
    ('iPhone 16',                'A18 chip, 6.1" Super Retina XDR display, 48MP camera', 'Apple',    12),
    ('Samsung Galaxy S25',       'Snapdragon 8 Elite, 6.2" Dynamic AMOLED 2X, Galaxy AI', 'Samsung',  24),
    ('Google Pixel 9',           'Tensor G4, 6.3" Actua display, Gemini built in',       'Google',   24),
    ('OnePlus 13',               'Snapdragon 8 Elite, Hasselblad camera, 100W charging',  'OnePlus',  12),
    ('Apple AirPods Pro 2',      'Active noise cancellation, USB-C MagSafe case',         'Apple',    12),
    ('Sony WH-1000XM5',          'Wireless noise-cancelling headphones, 30h battery',     'Sony',     12),
    ('Vodafone Pocket WiFi 5G',  'Portable 5G hotspot, connects up to 32 devices',        'Vodafone', 24),
    ('Apple Watch Series 10',    'Thinnest Apple Watch, wide-angle OLED display',         'Apple',    12),
    ('Samsung Galaxy Tab S10',   '11" Dynamic AMOLED 2X tablet with S Pen',               'Samsung',  24),
    ('Anker 65W USB-C Charger',  'GaN charger with 2 USB-C ports and 1 USB-A port',       'Anker',    18),
    ('Belkin MagSafe Car Mount', 'Magnetic vent mount for MagSafe iPhones',               'Belkin',   24),
    ('Spigen Phone Case',        'Slim protective case with military-grade drop protection', 'Spigen', 6)
) AS v(name, description, manufacturer, warranty_months)
JOIN products p ON p.name = v.name
WHERE NOT EXISTS (SELECT 1 FROM product_details);

-- Mock customers. Inserts only when the table is empty.
INSERT INTO customers (name, email)
SELECT v.name, v.email
FROM (VALUES
    ('Arjun Sharma',   'arjun.sharma@example.com'),
    ('Priya Nair',     'priya.nair@example.com'),
    ('Rahul Verma',    'rahul.verma@example.com'),
    ('Sneha Iyer',     'sneha.iyer@example.com'),
    ('Karthik Reddy',  'karthik.reddy@example.com')
) AS v(name, email)
WHERE NOT EXISTS (SELECT 1 FROM customers);

-- Mock orders (one-to-many: each customer has 0..n orders). Inserts only when the table is empty.
-- Karthik Reddy deliberately has no orders.
INSERT INTO orders (customer_id, order_date, total_amount, status)
SELECT c.id, v.order_date::date, v.total_amount, v.status
FROM (VALUES
    ('arjun.sharma@example.com',  '2026-10-02', 1248.99, 'DELIVERED'),
    ('arjun.sharma@example.com',  '2026-11-15',   39.99, 'DELIVERED'),
    ('arjun.sharma@example.com',  '2026-12-10',  379.99, 'SHIPPED'),
    ('priya.nair@example.com',    '2026-09-21',  899.99, 'DELIVERED'),
    ('priya.nair@example.com',    '2026-12-14',  149.90, 'PENDING'),
    ('rahul.verma@example.com',   '2026-11-30',  699.00, 'CANCELLED'),
    ('rahul.verma@example.com',   '2026-12-05',  799.00, 'SHIPPED'),
    ('rahul.verma@example.com',   '2026-12-16',   49.94, 'PENDING'),
    ('sneha.iyer@example.com',    '2026-12-01',  429.00, 'DELIVERED')
) AS v(email, order_date, total_amount, status)
JOIN customers c ON c.email = v.email
WHERE NOT EXISTS (SELECT 1 FROM orders);

-- Mock students. Inserts only when the table is empty.
INSERT INTO students (name, email)
SELECT v.name, v.email
FROM (VALUES
    ('Aditi Rao',      'aditi.rao@example.com'),
    ('Vikram Singh',   'vikram.singh@example.com'),
    ('Meera Pillai',   'meera.pillai@example.com'),
    ('Rohan Gupta',    'rohan.gupta@example.com'),
    ('Divya Menon',    'divya.menon@example.com')
) AS v(name, email)
WHERE NOT EXISTS (SELECT 1 FROM students);

-- Mock courses. Inserts only when the table is empty.
INSERT INTO courses (code, title, credits)
SELECT v.code, v.title, v.credits
FROM (VALUES
    ('CS101',  'Introduction to Programming', 4),
    ('CS201',  'Data Structures',             4),
    ('DB101',  'Database Systems',            3),
    ('WEB201', 'Web Development with Spring', 3),
    ('AI301',  'Machine Learning',            5)
) AS v(code, title, credits)
WHERE NOT EXISTS (SELECT 1 FROM courses);

-- Mock enrollments in the join table (many-to-many). Inserts only when the table is empty.
-- Divya Menon has no courses and AI301 has no students, to show that both sides can be empty.
INSERT INTO student_courses (student_id, course_id)
SELECT s.id, c.id
FROM (VALUES
    ('aditi.rao@example.com',    'CS101'),
    ('aditi.rao@example.com',    'CS201'),
    ('aditi.rao@example.com',    'DB101'),
    ('vikram.singh@example.com', 'CS101'),
    ('vikram.singh@example.com', 'WEB201'),
    ('meera.pillai@example.com', 'CS201'),
    ('meera.pillai@example.com', 'DB101'),
    ('meera.pillai@example.com', 'WEB201'),
    ('rohan.gupta@example.com',  'CS101')
) AS v(email, code)
JOIN students s ON s.email = v.email
JOIN courses  c ON c.code  = v.code
WHERE NOT EXISTS (SELECT 1 FROM student_courses);
