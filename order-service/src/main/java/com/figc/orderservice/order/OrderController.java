package com.figc.orderservice.order;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> create(@RequestParam Long productId,
                                        @RequestParam Integer quantity) {
        return ResponseEntity.ok(orderService.createOrder(productId, quantity));
    }
}