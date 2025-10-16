package com.example.departmentservice.controller;

import com.example.departmentservice.entity.Employee;
import com.example.departmentservice.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<String> createEmployee(@RequestBody Employee employee) {
        int rows = employeeService.createEmployee(employee);
        if (rows > 0) {
            return ResponseEntity.ok("Employee created successfully");
        } else {
            return ResponseEntity.badRequest().body("Failed to create employee");
        }
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<String> updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {
        employee.setId(id);
        int rows = employeeService.updateEmployee(employee);
        if (rows > 0) {
            return ResponseEntity.ok("Employee updated successfully");
        } else {
            return ResponseEntity.badRequest().body("Failed to update employee");
        }
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        int rows = employeeService.deleteEmployee(employee);
        if (rows > 0) {
            return ResponseEntity.ok("Employee deleted successfully");
        } else {
            return ResponseEntity.badRequest().body("Failed to delete employee");
        }
    }
    @GetMapping("/search/{fullName}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<List<Employee>> searchEmployee(@PathVariable String fullName) {
        List<Employee> employees = employeeService.searchEmployee(fullName);
        if (!employees.isEmpty()) {
            return ResponseEntity.ok(employees);
        }
        return ResponseEntity.noContent().build();
    }


}
