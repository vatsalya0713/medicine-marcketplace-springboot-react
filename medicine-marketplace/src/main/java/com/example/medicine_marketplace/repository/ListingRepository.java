package com.example.medicine_marketplace.repository;

import com.example.medicine_marketplace.entity.Listing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {

    /**
     *  Search medicines by name (case-insensitive) + optional in-stock filter.
     */
    @Query("SELECT l FROM Listing l JOIN l.medicine m " +
            "WHERE LOWER(m.name) LIKE LOWER(CONCAT('%',:q,'%')) " +
            "AND l.isActive = true " +
            "AND (:inStock IS NULL OR l.stock > 0)")
    Page<Listing> searchByMedicine(@Param("q") String q,
                                   @Param("inStock") Boolean inStock,
                                   Pageable pageable);

    /**
      Suggestion feature: find all active listings for given medicine IDs.
     */
    @Query("SELECT l FROM Listing l WHERE l.medicine.id IN :medicineIds AND l.isActive = true")
    List<Listing> findByMedicineIdIn(@Param("medicineIds") List<Long> medicineIds);

    /**
      Used to check if a listing already exists for a (medicineId, sellerId) pair.
      Helps us prevent duplicates and update existing listings instead.
     */
    @Query("SELECT l FROM Listing l WHERE l.medicine.id = :medicineId AND l.seller.id = :sellerId")
    Listing findByMedicineIdAndSellerId(@Param("medicineId") Long medicineId,
                                        @Param("sellerId") Long sellerId);
}
