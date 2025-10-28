package com.example.medicine_marketplace.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "listing",
        indexes = { @Index(name = "idx_med_price", columnList = "medicine_id, price") },
        uniqueConstraints = {@UniqueConstraint(columnNames = {"medicine_id","seller_id"})}
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Listing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    private Integer stock;
    private Boolean isActive = true;

    private LocalDateTime updatedAt;
}
