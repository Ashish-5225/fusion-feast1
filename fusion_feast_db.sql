CREATE DATABASE IF NOT EXISTS fusion_feast CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fusion_feast;

CREATE TABLE categories (
    category_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    description TEXT,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (category_id)
);

CREATE TABLE dishes (
    dish_id INT NOT NULL AUTO_INCREMENT,
    category_id INT NOT NULL,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    price DECIMAL(8,2) NOT NULL,
    icon VARCHAR(10),
    tag ENUM('veg','non-veg','chef','spicy') DEFAULT 'veg',
    tag_label VARCHAR(40),
    is_available TINYINT(1) DEFAULT 1,
    is_featured TINYINT(1) DEFAULT 0,
    calories INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (dish_id),
    CONSTRAINT fk_dish_category FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

CREATE TABLE customers (
    customer_id INT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20),
    city VARCHAR(80),
    loyalty_pts INT DEFAULT 0,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (customer_id)
);

CREATE TABLE tables (
    table_id INT NOT NULL AUTO_INCREMENT,
    table_number VARCHAR(10) NOT NULL UNIQUE,
    section VARCHAR(40),
    capacity INT NOT NULL,
    is_available TINYINT(1) DEFAULT 1,
    PRIMARY KEY (table_id)
);

CREATE TABLE reservations (
    reservation_id INT NOT NULL AUTO_INCREMENT,
    customer_id INT NOT NULL,
    table_id INT,
    reservation_date DATE NOT NULL,
    reservation_time TIME NOT NULL,
    guest_count INT NOT NULL DEFAULT 2,
    occasion VARCHAR(60),
    special_requests TEXT,
    status ENUM('pending','confirmed','cancelled','completed') DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (reservation_id),
    CONSTRAINT fk_res_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    CONSTRAINT fk_res_table FOREIGN KEY (table_id) REFERENCES tables(table_id)
);

CREATE TABLE orders (
    order_id INT NOT NULL AUTO_INCREMENT,
    reservation_id INT,
    customer_id INT,
    table_id INT,
    order_type ENUM('dine-in','takeaway','delivery') DEFAULT 'dine-in',
    status ENUM('placed','preparing','served','billed','cancelled') DEFAULT 'placed',
    total_amount DECIMAL(10,2) DEFAULT 0.00,
    discount DECIMAL(10,2) DEFAULT 0.00,
    tax_amount DECIMAL(10,2) DEFAULT 0.00,
    grand_total DECIMAL(10,2) DEFAULT 0.00,
    payment_mode ENUM('cash','card','upi','online') DEFAULT 'cash',
    payment_status ENUM('pending','paid','refunded') DEFAULT 'pending',
    placed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    served_at TIMESTAMP NULL,
    PRIMARY KEY (order_id)
);

CREATE TABLE order_items (
    item_id INT NOT NULL AUTO_INCREMENT,
    order_id INT NOT NULL,
    dish_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(8,2) NOT NULL,
    subtotal DECIMAL(8,2) GENERATED ALWAYS AS (quantity * unit_price) STORED,
    notes VARCHAR(200),
    PRIMARY KEY (item_id),
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT fk_oi_dish FOREIGN KEY (dish_id) REFERENCES dishes(dish_id)
);

CREATE TABLE staff (
    staff_id INT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('chef','sous_chef','server','manager','host') NOT NULL,
    email VARCHAR(120) UNIQUE,
    phone VARCHAR(20),
    hire_date DATE,
    salary DECIMAL(10,2),
    is_active TINYINT(1) DEFAULT 1,
    PRIMARY KEY (staff_id)
);

CREATE TABLE reviews (
    review_id INT NOT NULL AUTO_INCREMENT,
    customer_id INT NOT NULL,
    order_id INT,
    rating TINYINT NOT NULL,
    review_text TEXT,
    is_approved TINYINT(1) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (review_id),
    CONSTRAINT fk_rev_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE contact_messages (
    message_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    subject VARCHAR(200),
    message TEXT NOT NULL,
    is_read TINYINT(1) DEFAULT 0,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (message_id)
);

INSERT INTO categories (name, description, display_order) VALUES
('Starters',  'Small plates and appetisers', 1),
('Mains',     'Signature fusion entrees',    2),
('Desserts',  'Sweet endings',               3),
('Drinks',    'Cocktails and hot brews',     4);

INSERT INTO dishes (category_id, name, description, price, icon, tag, tag_label, is_featured, calories) VALUES
(1,'Gyoza Chaat','Pan-seared Japanese dumplings on spiced tamarind chole, yuzu chutney.',480.00,'🥟','chef','Chef Special',1,320),
(1,'Miso Falafel','Middle Eastern chickpea bites with white miso glaze and sesame-tahini foam.',380.00,'🧆','veg','Vegetarian',0,280),
(1,'Sriracha Prawn Bruschetta','Crispy sourdough, tiger prawns in sriracha-butter, micro basil.',560.00,'🦐','spicy','Spicy',0,380),
(1,'Panzanella Kachumber','Tuscan bread salad with desi tomatoes, cucumber and chaat masala.',340.00,'🥗','veg','Vegetarian',0,220),
(2,'Saffron Risotto Mughal','Arborio rice in royal saffron-keema broth, kesar cream.',880.00,'🍛','chef','Chef Special',1,680),
(2,'Tandoori Rack of Lamb','French-trimmed lamb, overnight tandoor marinade, rosemary jus.',1480.00,'🥩','spicy','Spicy',1,820),
(2,'Pho Nihari','Vietnamese bone broth with slow-cooked nihari beef, star anise.',920.00,'🍜','chef','Chef Special',0,590),
(2,'Thai Green Dal','Urad dal in coconut-lemongrass Thai green curry, kaffir lime.',640.00,'🫕','veg','Vegetarian',0,460),
(3,'Gulab Creme Brulee','French custard with rose water, cardamom brittle crust.',420.00,'🍮','veg','Vegetarian',0,380),
(3,'Mochi Gulab Jamun','Japanese rice-cake shell, warm gulab jamun filling, vanilla ice cream.',380.00,'🍡','chef','Chef Special',1,420),
(4,'Masala Aperol Spritz','Aperol, prosecco, sparkling water, chaat masala and mint.',580.00,'🍹','chef','Signature',1,180),
(4,'Kashmiri Chai Latte','Pink Noon chai with oat milk, rose petals and cardamom foam.',280.00,'🍵','veg','Vegetarian',0,90);

INSERT INTO tables (table_number, section, capacity) VALUES
('T01','Main Hall',2),('T02','Main Hall',2),('T03','Main Hall',4),
('T04','Main Hall',4),('T05','Main Hall',6),('T06','Terrace',4),
('T07','Terrace',4),('T08','Terrace',6),('CT1','Chef Table',8),
('PR1','Private',12);

INSERT INTO staff (full_name, role, email, phone, hire_date, salary) VALUES
('Aryan Mehta','chef','aryan@fusionfeast.in','+91-9876543210','2019-01-15',120000.00),
('Sunita Kapoor','sous_chef','sunita@fusionfeast.in','+91-9876543211','2019-03-01',85000.00),
('Rajiv Sharma','manager','rajiv@fusionfeast.in','+91-9876543212','2019-01-15',95000.00),
('Priya Nair','server','priya@fusionfeast.in','+91-9876543213','2020-06-01',35000.00),
('Mohan Das','server','mohan@fusionfeast.in','+91-9876543214','2021-02-15',35000.00);

INSERT INTO customers (first_name, last_name, email, phone, city, loyalty_pts) VALUES
('Priya','Sharma','priya.sharma@email.com','+91-9000000001','Delhi',320),
('Rohan','Joshi','rohan.joshi@email.com','+91-9000000002','Mumbai',150),
('Elena','Marchetti','elena.m@email.com','+39-3000000001','Milan',200);

INSERT INTO reservations (customer_id, table_id, reservation_date, reservation_time, guest_count, occasion, status) VALUES
(1,3,'2024-12-20','19:00:00',2,'Birthday','confirmed'),
(2,9,'2024-12-21','20:00:00',2,'Anniversary','confirmed'),
(3,10,'2024-12-22','19:30:00',4,'Casual Dining','pending');

INSERT INTO reviews (customer_id, rating, review_text, is_approved) VALUES
(1,5,'The Indo-Italian pasta was a revelation. Absolutely magical!',1),
(2,5,'Seven unforgettable courses. Best anniversary ever.',1),
(3,5,'Fusion Feast belongs in the top five restaurants worldwide.',1);
