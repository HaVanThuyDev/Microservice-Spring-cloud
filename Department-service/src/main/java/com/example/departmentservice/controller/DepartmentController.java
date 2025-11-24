package com.example.departmentservice.controller;

import com.example.departmentservice.entity.Department;
import com.example.departmentservice.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequiredArgsConstructor
@RequestMapping("locahost :8080/EMPLOYEE_LIST")

public class DepartmentController {
    private final DepartmentService departmentService;

    @GetMapping()
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<List<Department>> getAllDepartments() {
        return ResponseEntity.ok(departmentService.findAll());
    }

    @PostMapping()
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<String> createDepartment(@RequestBody Department department) {
        if (department.getCode()==null || department.getCode().trim().isEmpty()
        || department.getName() ==null || department.getName().trim().isEmpty()){
            return ResponseEntity.badRequest().body("Code and Name cannot be empty");
        }
        int rows = departmentService.create(department);
        if (rows > 0){
            return ResponseEntity.ok("Department created successfully");
        }else {
            return ResponseEntity.badRequest().body("Failed to create department");
        }

    }
    @PreAuthorize("hasAnyRole('MANAGER')")
    @PostMapping("/{id}")
    public ResponseEntity<String> updateDepartment( @PathVariable long id, @RequestBody Department department) {
        department.setId(id);
        int rows = departmentService.update(department);
        if (rows > 0){
            return ResponseEntity.ok("Department updated successfully");
        }else {
            return ResponseEntity.badRequest().body("Failed to update department");
        }
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<String> deleteDepartment(@PathVariable long id) {
        Department department = new Department();
        department.setId(id);
        int rows = departmentService.delete(department);
        if (rows > 0){
            return ResponseEntity.ok("Department deleted successfully");
        } else {
            return ResponseEntity.badRequest().body("Failed to delete department");
        }
    }
}