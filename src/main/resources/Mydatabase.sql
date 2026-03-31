create database if not exists SmartPhone_Store_Management;
use SmartPhone_Store_Management;

create table if not exists users (
    id int primary key auto_increment,
    name varchar(100) not null,
    email varchar(100) unique not null,
    password varchar(255) not null,
    phone varchar(15),
    address text,
    role enum('admin','customer') not null
);

create table if not exists categories (
    id int primary key auto_increment,
    name varchar(100) unique not null,
    status boolean default true
);

create table if not exists products (
    id int primary key auto_increment,
    name varchar(255) not null,
    category_id int,
    storage varchar(50),
    color varchar(50),
    price double not null,
    stock int not null,
    description text,
    status boolean default true,

    foreign key (category_id) references categories(id)
);

create table if not exists orders (
    id int primary key auto_increment,
    user_id int,
    total_price double,
    status enum('pending','shipping','delivered','cancelled') default 'pending',
    created_at datetime default current_timestamp,

    foreign key (user_id) references users(id)
);

create table if not exists order_details (
    id int primary key auto_increment,
    order_id int,
    product_id int,
    price double,
    quantity int,

    foreign key (order_id) references orders(id),
    foreign key (product_id) references products(id)
);

create table if not exists coupons (
    id int primary key auto_increment,
    code varchar(50) unique,
    discount_percent double,
    expired_date datetime,
    min_order_value double,
    used boolean default false
);

create table if not exists flash_sales (
    id int primary key auto_increment,
    product_id int,
    discount_percent double,
    start_time datetime,
    end_time datetime,

    foreign key (product_id) references products(id)
);

