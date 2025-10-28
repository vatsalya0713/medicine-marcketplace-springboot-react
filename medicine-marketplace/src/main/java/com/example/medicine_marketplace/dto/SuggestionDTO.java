package com.example.medicine_marketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SuggestionDTO {
    private boolean suggestionAvailable;
    private Double currentGrandTotal;
    private Double suggestedGrandTotal;
    private Double saving;
    private Long suggestedSellerId;
    private String suggestedSellerName;
    private List<ItemBreakdown> suggestedBreakdown;
    private List<SellerBreakdown> allSellerOptions;
    private String message;

    @Getter @Setter
    public static class ItemBreakdown {
        private Long medicineId;
        private String medicineName;
        private int quantity;
        private double unitPrice;
        private double subtotal;

    }


    @Getter @Setter
    public static class SellerBreakdown {
        private Long sellerId;
        private String sellerName;
        private double total;
        private List<ItemBreakdown> breakdown;
    }
}
