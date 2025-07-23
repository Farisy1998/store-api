package com.springboot.controllers;

import com.springboot.dtos.ProductDto;
import com.springboot.dtos.RegisterProductRequest;
import com.springboot.entities.Product;
import com.springboot.mappers.ProductMapper;
import com.springboot.repositories.CategoryRepository;
import com.springboot.repositories.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/products")
public class ProductController {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;

    @GetMapping()
    public List<ProductDto> getAllProducts(
            @RequestParam(name = "categoryId", required = false) Byte categoryId
    ) {
        List<Product> products;

        if(categoryId == null)
            products = productRepository.findAllWithCategory();
        else
            products = productRepository.findByCategoryId(categoryId);

        return products.stream().map(productMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id) {
        var product = productRepository.findById(id).orElse(null);

        if(product == null)
            return ResponseEntity.notFound().build();

        return ResponseEntity.ok(productMapper.toDto(product));
    }

    @PostMapping()
    public ResponseEntity<ProductDto> createProduct(
            @RequestBody RegisterProductRequest data,
            UriComponentsBuilder uriBuilder
    ) {
        var categoryId =data.getCategoryId();
        var category = categoryRepository.findById(categoryId).orElse(null);

        if(category == null)
            return ResponseEntity.badRequest().build();

        var product = productMapper.toEntity(data);
        product.setCategory(category);
        productRepository.save(product);

        var productDto = productMapper.toDto(product);

        var uri = uriBuilder
                .path("/products/{id}")
                .buildAndExpand(product.getId())
                .toUri();
        return ResponseEntity.created(uri).body(productDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable() Long id,
            @RequestBody ProductDto productDto
    ) {
        var category = categoryRepository.findById(productDto.getCategoryId()).orElse(null);

        if(category == null)
            return ResponseEntity.badRequest().build();

        var product = productRepository.findById(id).orElse(null);
        if(product == null)
            return ResponseEntity.notFound().build();

        productMapper.update(productDto, product);
        product.setCategory(category);
        productRepository.save(product);
        productDto.setId(product.getId());

        return ResponseEntity.ok(productDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id
    ) {
        var product = productRepository.findById(id).orElse(null);

        if(product == null)
            return ResponseEntity.notFound().build();

        productRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
