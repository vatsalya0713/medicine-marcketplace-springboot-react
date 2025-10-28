package com.example.medicine_marketplace.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderRequest {
    private List<OrderItemRequest> items;
    private Long suggestedSellerId;



    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class OrderItemRequest {
        private Long listingId;
        private Long medicineId;
        private Integer quantity;
    }
}
