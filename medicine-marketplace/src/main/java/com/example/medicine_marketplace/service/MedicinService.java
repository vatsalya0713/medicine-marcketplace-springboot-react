package com.example.medicine_marketplace.service;

import com.example.medicine_marketplace.entity.Medicine;
import com.example.medicine_marketplace.repository.MedicineRepository;
import jakarta.persistence.Id;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

@Service
public class MedicinService {
    @Autowired
    private MedicineRepository medicineRepository;

    public Medicine addMedicine(@RequestBody Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Medicine getMedicinesById(  long id) {

        Optional<Medicine> medicine= medicineRepository.findById(id);

        return medicine.orElse(null);
    }

    public List<Medicine> addMedicineMultiple(List<Medicine> medicine) {
        return medicineRepository.saveAll(medicine);
    }
}
