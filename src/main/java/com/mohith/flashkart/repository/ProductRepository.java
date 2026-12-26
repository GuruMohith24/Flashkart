package com.mohith.flashkart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mohith.flashkart.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

}