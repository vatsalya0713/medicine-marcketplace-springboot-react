package com.example.medicine_marketplace.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingRequest {
    private Long medicineId;
    private Long sellerId;
    private Double price;
    private Integer stock;
    private Boolean isActive;
}
