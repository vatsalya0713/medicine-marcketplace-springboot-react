package com.example.medicine_marketplace.controller;

import com.example.medicine_marketplace.dto.ListingRequest;
import com.example.medicine_marketplace.entity.Listing;
import com.example.medicine_marketplace.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    @Autowired
    private ListingService listingService;

    @PostMapping("/create")
    public ResponseEntity<Listing> addListing(@RequestBody ListingRequest request) {
        Listing listing = listingService.createBatchListings(List.of(request)).get(0);
        return new ResponseEntity<>(listing, HttpStatus.CREATED);
    }

    @PostMapping("/batch")
    public ResponseEntity<List<Listing>> addMultipleListings(@RequestBody List<ListingRequest> requests) {
        List<Listing> savedListings = listingService.createBatchListings(requests);
        return new ResponseEntity<>(savedListings, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Listing>> getAllListings() {
        return new ResponseEntity<>(listingService.getAllListings(), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Listing>> searchMedicines(
            @RequestParam String query,
            @RequestParam(defaultValue = "true") Boolean inStock,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return new ResponseEntity<>(listingService.searchMedicines(query, inStock, page, size), HttpStatus.OK);
    }
}
