package com.example.departmentservice.controller;

import com.example.departmentservice.entity.Insurance;
import com.example.departmentservice.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/Insurance")

public class InsuranceController {
    private final InsuranceService insuranceService;

    @GetMapping()
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public ResponseEntity<List<Insurance>> getAllInsurances() {
        return ResponseEntity.ok(insuranceService.getAllInsurance());
    }
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<String> createInsurance(@RequestBody Insurance insurance) {
        int rows = insuranceService.createInsurance(insurance);
        if (rows > 0) {
            return ResponseEntity.ok("add successfully");
        }else {
            return ResponseEntity.badRequest().body("add failed");
        }
    }
    @PostMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<String> updateInsurance(@PathVariable Long id,@RequestBody Insurance insurance) {
        insurance.setId(id);
        insuranceService.updateInsurance(insurance);
        int rows = insuranceService.updateInsurance(insurance);
        if (rows > 0) {
            return ResponseEntity.ok("update successfully");
        }else {
            return ResponseEntity.badRequest().body("update failed");
        }

    }
    @DeleteMapping("{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<String> deleteInsurance(@PathVariable Long id) {
        Insurance insurance = new Insurance();
        insurance.setId(id);
        insuranceService.deleteInsurance(insurance);
        int rows = insuranceService.deleteInsurance(insurance);
        if (rows > 0) {
            return ResponseEntity.ok("delete successfully");
        }else {
            return ResponseEntity.badRequest().body("delete failed");
        }
    }
}
