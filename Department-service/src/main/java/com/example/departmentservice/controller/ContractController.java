package com.example.departmentservice.controller;

import com.example.departmentservice.service.ContractService;
import com.example.departmentservice.entity.Contract;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/Contract")
public class ContractController {

    private final ContractService contractService;

    @GetMapping()
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public ResponseEntity<List<Contract>> getAllContracts() {
        return ResponseEntity.ok(contractService.findAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER')")
    public ResponseEntity<String> createContract(@RequestBody Contract contract) {
        int rows = contractService.create(contract);
        if (rows > 0) {
            return ResponseEntity.ok("add successfully");
        }else {
            return ResponseEntity.badRequest().body("add failed");
        }
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER')")
    public ResponseEntity<String> updateContract(@PathVariable long id,@RequestBody Contract contract) {
        contract.setId(id);
        int rows = contractService.update(contract);
        if (rows > 0) {
            return ResponseEntity.ok("update successful");
        }else {
            return ResponseEntity.badRequest().body("update failed");
        }
    }
    @DeleteMapping("{id}")
    @PreAuthorize("hasAnyRole('MANAGER')")
    public ResponseEntity<String> deleteContract(@PathVariable long id) {
        Contract contract = new Contract();
        contract.setId(id);
        int rows = contractService.delete(contract);
        if (rows > 0) {
            return ResponseEntity.ok("delete successful");
        } else {
            return ResponseEntity.badRequest().body("delete failed");
        }
    }
}
