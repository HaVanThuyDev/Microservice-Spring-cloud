package com.example.departmentservice.service;


import com.example.departmentservice.entity.Insurance;
import com.example.departmentservice.repository.InsuranceRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class InsuranceService {
    private final InsuranceRepository insuranceRepository;

    public List<Insurance> getAllInsurance() {
        return insuranceRepository.findAll();
    }
    public int createInsurance(Insurance insurance) {
        return insuranceRepository.create(insurance);
    }
    public int updateInsurance(Insurance insurance) {
        return insuranceRepository.update(insurance);
    }
    public int deleteInsurance(Insurance insurance) {
        return insuranceRepository.delete(insurance.getId());
    }
}
