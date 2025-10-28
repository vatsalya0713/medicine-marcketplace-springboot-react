package com.example.medicine_marketplace.controller;

import com.example.medicine_marketplace.entity.Seller;
import com.example.medicine_marketplace.repository.SellerRepository;
import com.example.medicine_marketplace.service.SellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {

    @Autowired
    private SellerService sellerService;


    @PostMapping("/create")
    public Seller addSeller(@RequestBody Seller seller) {
        return sellerService.addSeller(seller);
    }

    @PostMapping("/MultipleCreate")
    public  List<Seller> addMultipleSeller(@RequestBody List< Seller> seller) {
        return sellerService.addMultipleSeller(seller);
    }

    @GetMapping("/getAllSeller")
    public List<Seller> getAllSellers() {
        return sellerService.getAllSellers();
    }


    @GetMapping("/getSellerById/{id}")
    public Seller getSellersBYId(@PathVariable Long id) {
        return sellerService.getSellersBYId(id);
    }
}

