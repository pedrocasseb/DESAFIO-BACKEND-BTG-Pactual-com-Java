package com.btgpactual.orderms.controller;

import com.btgpactual.orderms.controller.dto.ApiResponse;
import com.btgpactual.orderms.controller.dto.OrderResponse;
import com.btgpactual.orderms.controller.dto.PaginationResponse;
import com.btgpactual.orderms.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/customers/{customerId}/orders")
    public ResponseEntity<ApiResponse<OrderResponse>> listOrders(
            @RequestParam(name = "page", defaultValue = "0") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @PathVariable Long customerId
    ) {
        Page<OrderResponse> body = orderService.findAllByCustomerId(customerId, PageRequest.of(page, pageSize));
        var totalOnOrders = orderService.findTotalOnOrdersByCustomerId(customerId);

        return ResponseEntity.ok(new ApiResponse<>(Map.of("totalOnOrders", totalOnOrders), body.getContent(), PaginationResponse.fromPage(body)));
    }
}
