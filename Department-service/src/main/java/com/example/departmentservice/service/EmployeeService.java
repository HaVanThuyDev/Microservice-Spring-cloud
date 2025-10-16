package com.example.departmentservice.service;

import com.example.departmentservice.entity.Employee;
import com.example.departmentservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@RequiredArgsConstructor
@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    public List<Employee> getAllEmployees(){
        return employeeRepository.findAllWithDepartment();
    }
    public int createEmployee(Employee employee){
        return employeeRepository.create(employee);
    }
    public int updateEmployee(Employee employee){
        return employeeRepository.update(employee);
    }
    public int deleteEmployee(Employee employee){
        return employeeRepository.delete(employee.getId());
    }
    public List<Employee> searchEmployee(String fullName) {
        return employeeRepository.SearchByname(fullName);
    }

}
