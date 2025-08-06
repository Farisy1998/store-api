create table order_items (
    id bigint not null auto_increment primary key,
    order_id bigint not null,
    product_id bigint not null,
    unit_price decimal(10, 2) not null,
    quantity int not null,
    total_price decimal(10, 2) not null,
    foreign key (order_id) references orders(id),
    foreign key (product_id) references products(id)
)