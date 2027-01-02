package com.mohith.flashkart.service;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.mohith.flashkart.dto.ProductRequest;
import com.mohith.flashkart.dto.ProductResponse;
import com.mohith.flashkart.entity.Product;
import com.mohith.flashkart.exception.ResourceNotFoundException;
import com.mohith.flashkart.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(p -> new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getStockQuantity())).toList();
    }

    @Cacheable(value = "products", key = "#id")
    public ProductResponse getProductById(Long id) {
        return productRepository.findById(id)
                .map(p -> new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getStockQuantity()))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();
        product.setName(request.name());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        Product savedProduct = productRepository.save(product);
        return new ProductResponse(savedProduct.getId(), savedProduct.getName(), savedProduct.getPrice(),
                savedProduct.getStockQuantity());
    }
}
