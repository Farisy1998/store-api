package com.springboot.services;

import com.springboot.dtos.ProductDto;
import com.springboot.dtos.RegisterProductRequest;
import com.springboot.entities.Product;
import com.springboot.exceptions.CategoryNotFoundException;
import com.springboot.exceptions.ProductNotFoundException;
import com.springboot.mappers.ProductMapper;
import com.springboot.repositories.CategoryRepository;
import com.springboot.repositories.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ProductService {
    private CategoryRepository categoryRepository;
    private ProductMapper productMapper;
    private ProductRepository productRepository;

    public ProductDto createProduct(RegisterProductRequest productRequest) {
        var categoryId =productRequest.getCategoryId();
        var category = categoryRepository.findById(categoryId).orElse(null);

        if(category == null)
            throw new CategoryNotFoundException();

        var product = productMapper.toEntity(productRequest);
        product.setCategory(category);
        productRepository.save(product);

        return productMapper.toDto(product);
    }

    public List<ProductDto> getProductsByCategory(Byte categoryId) {
        List<Product> products;

        if(categoryId == null)
            products = productRepository.findAllWithCategory();
        else
            products = productRepository.findByCategoryId(categoryId);

        return products.stream()
                .map(productMapper::toDto)
                .toList();
    }

    public ProductDto getProduct(Long productId) {
        var product = productRepository.findById(productId).orElse(null);

        if(product == null)
            throw new ProductNotFoundException();

        return productMapper.toDto(product);
    }

    public void updateProduct(Long productId, ProductDto productDto) {
        var category = categoryRepository.findById(productDto.getCategoryId()).orElse(null);

        if(category == null)
            throw new CategoryNotFoundException();

        var product = productRepository.findById(productId).orElse(null);
        if(product == null)
            throw new ProductNotFoundException();

        productMapper.update(productDto, product);
        product.setCategory(category);
        productRepository.save(product);
        productDto.setId(product.getId());
    }

    public void deleteProduct(Long productId) {
        var product = productRepository.findById(productId).orElse(null);

        if(product == null)
            throw new ProductNotFoundException();

        productRepository.deleteById(productId);
    }
}
