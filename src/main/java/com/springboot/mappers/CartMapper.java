package com.springboot.mappers;

import com.springboot.dtos.CartDto;
import com.springboot.dtos.CartItemDto;
import com.springboot.entities.Cart;
import com.springboot.entities.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(expression = "java(cart.getTotalPrice())", target = "totalPrice")
    CartDto toDto(Cart cart);

    @Mapping(source = "product", target = "cartProductDto")
    @Mapping(expression = "java(cartItem.getTotalPrice())", target = "totalPrice")
    CartItemDto toDto(CartItem cartItem);
}
