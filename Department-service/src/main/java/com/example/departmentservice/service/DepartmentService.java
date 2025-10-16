package com.example.departmentservice.service;

import java.util.List;
import com.example.departmentservice.entity.Department;
import com.example.departmentservice.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    public List<Department> findAll() {
        return departmentRepository.findAllWithEmployees();
    }
    public int create(Department department) {
        return departmentRepository.create(department);
    }
    public int update(Department department) {
        return departmentRepository.update(department);
    }
    public int delete(Department department) {
        return departmentRepository.delete(department.getId());
    }
}
