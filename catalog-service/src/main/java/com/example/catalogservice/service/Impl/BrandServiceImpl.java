package com.example.catalogservice.service.Impl;

import com.example.catalogservice.dto.BrandDto;
import com.example.catalogservice.entity.Brand;
import com.example.catalogservice.repository.BrandRepository;
import com.example.catalogservice.service.BrandService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Override
    public BrandDto createBrand(BrandDto brandDto) {
        // Kiểm tra trùng code
        brandRepository.findByCode(brandDto.getCode()).ifPresent(b -> {
            throw new IllegalArgumentException("Brand code '" + b.getCode() + "' already exists.");
        });

        // Cho phép cùng name nhưng khác code
        Brand brand = mapToEntity(brandDto);
        Brand savedBrand = brandRepository.save(brand);
        return mapToDto(savedBrand);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandDto> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BrandDto getBrandById(Long id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Brand not found with id: " + id));
        return mapToDto(brand);
    }

    @Override
    public BrandDto updateBrand(Long id, BrandDto brandDto) {
        Brand existingBrand = brandRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Brand not found with id: " + id));

        // Chỉ cập nhật name, logo, description (code thường không đổi)
        existingBrand.setName(brandDto.getName());
        existingBrand.setLogoUrl(brandDto.getLogoUrl());
        existingBrand.setDescription(brandDto.getDescription());

        Brand updatedBrand = brandRepository.save(existingBrand);
        return mapToDto(updatedBrand);
    }

    @Override
    public void deleteBrand(Long id) {
        if (!brandRepository.existsById(id)) {
            throw new EntityNotFoundException("Brand not found with id: " + id);
        }
        brandRepository.deleteById(id);
    }

    private BrandDto mapToDto(Brand brand) {
        return new BrandDto(
                brand.getId(),
                brand.getCode(),
                brand.getName(),
                brand.getLogoUrl(),
                brand.getDescription()
        );
    }

    private Brand mapToEntity(BrandDto dto) {
        Brand brand = new Brand();
        brand.setCode(dto.getCode());
        brand.setName(dto.getName());
        brand.setLogoUrl(dto.getLogoUrl());
        brand.setDescription(dto.getDescription());
        return brand;
    }
}
