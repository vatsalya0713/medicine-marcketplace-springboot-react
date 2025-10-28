package com.example.medicine_marketplace.service;

import com.example.medicine_marketplace.dto.ListingRequest;
import com.example.medicine_marketplace.entity.Listing;
import com.example.medicine_marketplace.entity.Medicine;
import com.example.medicine_marketplace.entity.Seller;
import com.example.medicine_marketplace.repository.ListingRepository;
import com.example.medicine_marketplace.repository.MedicineRepository;
import com.example.medicine_marketplace.repository.SellerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ListingService {

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private SellerRepository sellerRepository;

    /**
     * ✅ Create single listing safely
     */
    @Transactional
    public Listing createListing(Listing receivedListing) {

        if (receivedListing.getMedicine() == null || receivedListing.getSeller() == null) {
            throw new RuntimeException("❌ Medicine or Seller details missing in request.");
        }

        Optional<Medicine> medicineOpt = medicineRepository.findById(receivedListing.getMedicine().getId());
        Optional<Seller> sellerOpt = sellerRepository.findById(receivedListing.getSeller().getId());

        if (medicineOpt.isEmpty() || sellerOpt.isEmpty()) {
            throw new RuntimeException("❌ Invalid Medicine ID or Seller ID.");
        }

        // Check for existing listing
        Listing existing = listingRepository.findByMedicineIdAndSellerId(
                medicineOpt.get().getId(),
                sellerOpt.get().getId()
        );

        if (existing != null) {
            existing.setPrice(receivedListing.getPrice());
            existing.setStock(receivedListing.getStock());
            existing.setIsActive(receivedListing.getIsActive() != null ? receivedListing.getIsActive() : true);
            existing.setUpdatedAt(LocalDateTime.now());
            System.out.println("🔁 Updated listing for medicineId=" + existing.getMedicine().getId() +
                    ", sellerId=" + existing.getSeller().getId());
            return listingRepository.save(existing);
        }

        Listing newListing = new Listing();
        newListing.setMedicine(medicineOpt.get());
        newListing.setSeller(sellerOpt.get());
        newListing.setPrice(receivedListing.getPrice());
        newListing.setStock(receivedListing.getStock());
        newListing.setIsActive(receivedListing.getIsActive() != null ? receivedListing.getIsActive() : true);
        newListing.setUpdatedAt(LocalDateTime.now());

        return listingRepository.save(newListing);
    }

    /**
     * ✅ Create or update multiple listings in batch
     */
    @Transactional
    public List<Listing> createBatchListings(List<ListingRequest> requests) {
        List<Listing> listingsToSave = new ArrayList<>();

        for (ListingRequest req : requests) {
            if (req.getMedicineId() == null || req.getSellerId() == null) {
                throw new RuntimeException("❌ Missing medicineId or sellerId in request body.");
            }

            Medicine medicine = medicineRepository.findById(req.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("❌ Medicine not found with ID: " + req.getMedicineId()));
            Seller seller = sellerRepository.findById(req.getSellerId())
                    .orElseThrow(() -> new RuntimeException("❌ Seller not found with ID: " + req.getSellerId()));

            Listing existing = listingRepository.findByMedicineIdAndSellerId(req.getMedicineId(), req.getSellerId());

            if (existing != null) {
                // 🔁 Update existing record
                System.out.println("🔁 Updating listing for medicineId=" + req.getMedicineId() + ", sellerId=" + req.getSellerId());
                existing.setPrice(BigDecimal.valueOf(req.getPrice()));
                existing.setStock(req.getStock());
                existing.setIsActive(req.getIsActive() != null ? req.getIsActive() : true);
                existing.setUpdatedAt(LocalDateTime.now());
                listingsToSave.add(existing);
            } else {
                // 🆕 Create new record
                Listing listing = new Listing();
                listing.setMedicine(medicine);
                listing.setSeller(seller);
                listing.setPrice(BigDecimal.valueOf(req.getPrice()));
                listing.setStock(req.getStock());
                listing.setIsActive(req.getIsActive() != null ? req.getIsActive() : true);
                listing.setUpdatedAt(LocalDateTime.now());
                listingsToSave.add(listing);
            }
        }

        return listingRepository.saveAll(listingsToSave);
    }

    /**
     * ✅ Get all listings
     */
    public List<Listing> getAllListings() {
        return listingRepository.findAll();
    }

    /**
     * ✅ Search listings by medicine name (sorted by price)
     */
    public Page<Listing> searchMedicines(String query, Boolean inStock, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("price").ascending());
        return listingRepository.searchByMedicine(query, inStock, pageable);
    }
}
