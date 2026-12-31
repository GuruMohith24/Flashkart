package com.mohith.flashkart.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mohith.flashkart.dto.OrderRequest;
import com.mohith.flashkart.dto.OrderResponse;
import com.mohith.flashkart.entity.Order;
import com.mohith.flashkart.entity.OrderStatus;
import com.mohith.flashkart.entity.Product;
import com.mohith.flashkart.exception.InsufficientStockException;
import com.mohith.flashkart.exception.ResourceNotFoundException;
import com.mohith.flashkart.repository.OrderRepository;
import com.mohith.flashkart.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse placeOrder(OrderRequest request){
        Product product = productRepository.findByIdForUpdate(request.productId())
        .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.productId()));
        if(product.getStockQuantity() < request.quantity()){
            throw new InsufficientStockException("There is no sufficient stock");
        }
        product.setStockQuantity(product.getStockQuantity() - request.quantity());
        productRepository.save(product);
        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(request.quantity()));
        Order order = new Order(product.getId(),request.userId(),request.quantity(),totalAmount,OrderStatus.CONFIRMED);
        Order savedOrder = orderRepository.save(order);
        return new OrderResponse(savedOrder.getId(),savedOrder.getProductId(),savedOrder.getUserId(),savedOrder.getQuantity(),savedOrder.getTotalAmount(),savedOrder.getStatus(),savedOrder.getCreatedAt());
    }

    @Transactional
    public OrderResponse placeOrderOptimistic(OrderRequest request){
        Product product = productRepository.findById(request.productId())
        .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.productId()));
        if(product.getStockQuantity() < request.quantity()){
            throw new InsufficientStockException("There is no sufficient stock");
        }
        product.setStockQuantity(product.getStockQuantity() - request.quantity());
        productRepository.save(product);
        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(request.quantity()));
        Order order = new Order(product.getId(),request.userId(),request.quantity(),totalAmount,OrderStatus.CONFIRMED);
        Order savedOrder = orderRepository.save(order);
        return new OrderResponse(savedOrder.getId(),savedOrder.getProductId(),savedOrder.getUserId(),savedOrder.getQuantity(),savedOrder.getTotalAmount(),savedOrder.getStatus(),savedOrder.getCreatedAt());
    }
}
