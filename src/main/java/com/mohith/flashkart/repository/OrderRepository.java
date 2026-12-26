package com.mohith.flashkart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mohith.flashkart.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long>{

    
}
