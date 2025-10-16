package com.example.departmentservice.service;

import com.example.departmentservice.entity.Contract;
import com.example.departmentservice.repository.ContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractService {
    private final ContractRepository contractRepository;

    public List<Contract> findAll() {
        return contractRepository.findAll();
    }

    public List<Contract> findAll(Long employeeId) {
        return contractRepository.findByEmployeeId(employeeId);
    }

    public int create(Contract contract) {
        return contractRepository.create(contract);
    }

    public int update(Contract contract) {
        return contractRepository.update(contract);
    }

    public int delete(Contract contract) {
        return contractRepository.delete(contract.getId());
    }
}

