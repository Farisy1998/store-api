package com.springboot.controllers;

import com.springboot.dtos.ProductDto;
import com.springboot.dtos.RegisterProductRequest;
import com.springboot.exceptions.CategoryNotFoundException;
import com.springboot.mappers.ProductMapper;
import com.springboot.repositories.CategoryRepository;
import com.springboot.repositories.ProductRepository;
import com.springboot.services.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;

    @PostMapping()
    public ResponseEntity<ProductDto> createProduct(
            @RequestBody RegisterProductRequest data,
            UriComponentsBuilder uriBuilder
    ) {
        var productDto = productService.createProduct(data);

        var uri = uriBuilder
                .path("/products/{id}")
                .buildAndExpand(productDto.getId())
                .toUri();
        return ResponseEntity.created(uri).body(productDto);
    }

    @GetMapping()
    public ResponseEntity<List<ProductDto>> getAllProducts(
            @RequestParam(name = "categoryId", required = false) Byte categoryId
    ) {
        var productsDto = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(productsDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id) {
        var productDto = productService.getProduct(id);
        return ResponseEntity.ok(productDto);
    }


    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable() Long id,
            @RequestBody ProductDto productDto
    ) {
        productService.updateProduct(id, productDto);
        return ResponseEntity.ok(productDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id
    ) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleCategoryNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("error", "Category not found")
        );
    }
}
