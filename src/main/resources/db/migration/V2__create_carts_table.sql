create table carts (
    id binary(16) default (uuid_to_bin(uuid())) not null primary key,
    date_created date not null default (curdate())
);

create table cart_items (
    id bigint not null auto_increment primary key,
    cart_id binary(16) not null,
    product_id bigint not null,
    quantity int not null default 1,
    foreign key (cart_id) references carts (id) on delete cascade,
    foreign key (product_id) references products (id) on delete cascade,
    unique key (cart_id, product_id)
)