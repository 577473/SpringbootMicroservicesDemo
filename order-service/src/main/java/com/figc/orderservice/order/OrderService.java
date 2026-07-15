package com.figc.orderservice.order;

import com.figc.orderservice.product.ProductClient;
import com.figc.orderservice.product.ProductResponseDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductClient productClient;
    private final OrderRepository orderRepository;

    @CircuitBreaker(name = "productService", fallbackMethod = "createOrderFallback")
    public Order createOrder(Long productId, Integer quantity) {
        ProductResponseDTO product = productClient.getProduct(productId);

        if (product.availableQuantity() < quantity) {
            throw new IllegalArgumentException("Not enough stock");
        }

        double totalPrice = product.price() * quantity;

        Order order = Order.builder()
                .productId(productId)
                .quantity(quantity)
                .totalPrice(totalPrice)
                .status("CREATED")
                .build();

        return orderRepository.save(order);
    }

    public Order createOrderFallback(Long productId, Integer quantity, Throwable t) {
        // We can store a FAILED order or return a dummy object
        Order failedOrder = Order.builder()
                .productId(productId)
                .quantity(quantity)
                .status("FAILED")
                .totalPrice(0.0)
                .build();

        return orderRepository.save(failedOrder);
    }
}