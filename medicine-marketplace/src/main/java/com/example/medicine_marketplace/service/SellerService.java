package com.example.medicine_marketplace.service;

import com.example.medicine_marketplace.entity.Seller;
import com.example.medicine_marketplace.repository.SellerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

@Service
public class SellerService {
    @Autowired
     private SellerRepository sellerRepository;

    public Seller addSeller(@RequestBody Seller seller) {
        return sellerRepository.save(seller);
    }

    public List<Seller> getAllSellers() {
        return sellerRepository.findAll();
    }

    public Seller getSellersBYId(Long id) {

        Optional<Seller> seller =  sellerRepository.findById(id);

        return seller.orElse(null);
    }

    public List<Seller> addMultipleSeller(List<Seller> seller) {

        return sellerRepository.saveAll(seller);
    }
}
