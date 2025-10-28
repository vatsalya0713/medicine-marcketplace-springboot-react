package com.example.medicine_marketplace.controller;



import com.example.medicine_marketplace.entity.Medicine;

import com.example.medicine_marketplace.service.MedicinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    @Autowired
    private MedicinService medicinService;

    // ✅ Add new medicine
    @PostMapping("/create")
    public Medicine addMedicine(@RequestBody Medicine medicine) {
        return medicinService.addMedicine(medicine);
    }

    @PostMapping("/MultipleCreate")
    public List<Medicine> addMedicineMultiple(@RequestBody List< Medicine> medicine) {
        return medicinService.addMedicineMultiple(medicine);
    }

    // ✅ Get all medicines
    @GetMapping("/getAllMedicine")
    public List<Medicine> getAllMedicines() {
        return medicinService.getAllMedicines();
    }


    @GetMapping("/getMedicinById/{id}")
    public Medicine getMedicinesById(@PathVariable Long id) {
        return medicinService.getMedicinesById( id);
    }
}

