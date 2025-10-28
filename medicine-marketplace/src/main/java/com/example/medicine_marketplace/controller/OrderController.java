package com.example.medicine_marketplace.controller;

import com.example.medicine_marketplace.dto.OrderRequest;
import com.example.medicine_marketplace.dto.SuggestionDTO;
import com.example.medicine_marketplace.entity.Order;
import com.example.medicine_marketplace.security.JwtUtil;
import com.example.medicine_marketplace.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody OrderRequest orderRequest,
                                        @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(token);

            // now returns list of orders (one or many)
            List<Order> orders = orderService.placeOrder(orderRequest, email);

            double combined = orders.stream()
                    .map(o -> o.getTotalAmount().doubleValue())
                    .reduce(0.0, Double::sum);

            List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "message", "✅ Order(s) placed successfully!",
                    "orderCount", orders.size(),
                    "orderIds", orderIds,
                    "combinedTotal", combined
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "❌ Failed to place order", "details", e.getMessage()));
        }
    }

    @PostMapping("/preview-suggestion")
    public ResponseEntity<?> previewSuggestion(@RequestBody OrderRequest orderRequest,
                                               @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            SuggestionDTO suggestion = orderService.suggestSingleSellerOption(orderRequest);

            Map<String, Object> resp = new HashMap<>();
            resp.put("suggestionAvailable", suggestion.isSuggestionAvailable());
            resp.put("message", suggestion.getMessage());
            resp.put("suggestedSellerName", suggestion.getSuggestedSellerName());
            resp.put("suggestedSellerId", suggestion.getSuggestedSellerId());
            resp.put("saving", suggestion.getSaving());
            resp.put("currentTotal", suggestion.getCurrentGrandTotal());
            resp.put("suggestedTotal", suggestion.getSuggestedGrandTotal());
            resp.put("suggestedBreakdown", suggestion.getSuggestedBreakdown());
            resp.put("allSellerOptions", suggestion.getAllSellerOptions());

            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "❌ Failed to preview suggestion", "details", e.getMessage()));
        }
    }
}
