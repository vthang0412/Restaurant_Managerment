-- =============================
-- 1. DATABASE
-- =============================
create database if not exists restaurant_management;
use restaurant_management;

-- =============================
-- 2. ROLES
-- =============================
create table roles(
                      id int primary key auto_increment,
                      name varchar(50) unique not null
);

insert into roles(name) values
                            ('MANAGER'),
                            ('CHEF'),
                            ('CUSTOMER');

-- =============================
-- 3. USERS
-- =============================
create table users(
                      id int primary key auto_increment,
                      username varchar(100) unique not null,
                      password varchar(255) not null,
                      role_id int not null,
                      status enum('ACTIVE','BANNED') default 'ACTIVE',
                      created_at timestamp default current_timestamp,
                      foreign key(role_id) references roles(id)
);

-- =============================
-- 4. CATEGORIES
-- =============================
create table categories(
                           id int primary key auto_increment,
                           name varchar(100) unique not null
);

-- =============================
-- 5. MENU
-- =============================
create table menu_items(
                           id int primary key auto_increment,
                           name varchar(150) not null,
                           price decimal(10,2) not null,
                           category_id int,
                           stock int default 0,
                           is_available boolean default true,
                           foreign key(category_id) references categories(id),
                           constraint chk_price check(price > 0)
);

-- =============================
-- 6. TABLES
-- =============================
create table tables(
                       id int primary key auto_increment,
                       table_number int unique not null,
                       capacity int not null,
                       status enum('EMPTY','OCCUPIED') default 'EMPTY'
);

-- =============================
-- 7. ORDERS
-- =============================
create table orders(
                       id int primary key auto_increment,
                       user_id int not null,
                       table_id int not null,
                       status enum('OPEN','CLOSED') default 'OPEN',
                       created_at timestamp default current_timestamp,
                       foreign key(user_id) references users(id),
                       foreign key(table_id) references tables(id)
);

-- =============================
-- 8. ORDER ITEMS
-- =============================
create table order_items(
                            id int primary key auto_increment,
                            order_id int not null,
                            menu_item_id int not null,
                            quantity int not null,
                            price_at_order decimal(10,2) not null,
                            status enum('PENDING','COOKING','READY','SERVED') default 'PENDING',
                            foreign key(order_id) references orders(id),
                            foreign key(menu_item_id) references menu_items(id),
                            constraint chk_quantity check(quantity > 0)
);

-- =============================
-- 9. PAYMENTS
-- =============================
create table payments(
                         id int primary key auto_increment,
                         order_id int unique,
                         total_amount decimal(10,2) not null,
                         payment_method enum('CASH','CARD','BANKING') default 'CASH',
                         paid_at timestamp,
                         status enum('PENDING','PAID','FAILED') default 'PENDING',
                         foreign key(order_id) references orders(id)
);

-- =============================
-- 10. REVIEWS
-- =============================
create table reviews(
                        id int primary key auto_increment,
                        user_id int not null,
                        menu_item_id int not null,
                        rating int not null,
                        comment text,
                        created_at timestamp default current_timestamp,
                        foreign key(user_id) references users(id),
                        foreign key(menu_item_id) references menu_items(id),
                        constraint chk_rating check(rating >=1 and rating <=5),
                        unique(user_id, menu_item_id)
);

-- =============================
-- 11. INDEX
-- =============================
create index idx_order_user on orders(user_id);
create index idx_order_table on orders(table_id);
create index idx_orderitem_order on order_items(order_id);
create index idx_menu_category on menu_items(category_id);

-- =============================
-- 12. DATA SAMPLE (PASSWORD = 123456 -> MD5)
-- =============================
insert into users(username, password, role_id) values
                                                   ('admin','e10adc3949ba59abbe56e057f20f883e',1),
                                                   ('chef1','e10adc3949ba59abbe56e057f20f883e',2);
-- categories
insert into categories(name) values ('Food'),('Drink');

-- menu
insert into menu_items(name,price,category_id,stock) values
                                                         ('Com rang',30000,1,10),
                                                         ('Pho bo',40000,1,10),
                                                         ('Tra da',5000,2,100),
                                                         ('Nuoc ngot',15000,2,50);

-- tables
insert into tables(table_number,capacity,status) values
                                                     (1,4,'EMPTY'),
                                                     (2,4,'EMPTY'),
                                                     (3,6,'EMPTY');