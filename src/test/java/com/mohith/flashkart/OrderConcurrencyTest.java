package com.mohith.flashkart;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.mohith.flashkart.dto.OrderRequest;
import com.mohith.flashkart.entity.Product;
import com.mohith.flashkart.repository.OrderRepository;
import com.mohith.flashkart.repository.ProductRepository;
import com.mohith.flashkart.service.OrderService;

@SpringBootTest
public class OrderConcurrencyTest {
    @Autowired
    OrderService orderService;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    OrderRepository orderRepository;

    @Test
    void concurrentOrdersShouldNotOversellOptimistic() throws InterruptedException {
        Product product = new Product();
        product.setName("Concurrency Drop");
        product.setPrice(new BigDecimal("1000.00"));
        product.setStockQuantity(10);
        Product savedProduct = productRepository.save(product);
        int totalThreads = 50;
        ExecutorService executor = Executors.newFixedThreadPool(totalThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(totalThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        for (int i = 0; i < totalThreads; i++) {
            final int userIndex = i;
            executor.submit(()->{
                try {
                    startLatch.await();
                    orderService.placeOrderOptimistic(new OrderRequest(product.getId(), "user-" + userIndex, 1));
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
                
        }
        startLatch.countDown();
        doneLatch.await();
        executor.shutdown();
        Product savedId = productRepository.findById(product.getId()).orElseThrow();
        System.out.println("OPTIMISTIC -> "+"Success:" + successCount.get() + " | Failed: " + failureCount.get() + " | Remaining stock: " + savedId.getStockQuantity());
    }
    @Test
    void concurrentOrdersShouldNotOversell() throws InterruptedException {
        Product product = new Product();
        product.setName("Concurrency Drop");
        product.setPrice(new BigDecimal("1000.00"));
        product.setStockQuantity(10);
        Product savedProduct = productRepository.save(product);
        int totalThreads = 50;
        ExecutorService executor = Executors.newFixedThreadPool(totalThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(totalThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        for (int i = 0; i < totalThreads; i++) {
            final int userIndex = i;
            executor.submit(()->{
                try {
                    startLatch.await();
                    orderService.placeOrder(new OrderRequest(product.getId(), "user-" + userIndex, 1));
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
                
        }
        startLatch.countDown();
        doneLatch.await();
        executor.shutdown();
        Product savedId = productRepository.findById(product.getId()).orElseThrow();
        System.out.print("Success:" + successCount.get() + " | Failed: " + failureCount.get() + " | Remaining stock: " + savedId.getStockQuantity());
    }
}
