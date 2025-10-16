package com.example.catalogservice.service;

import com.example.catalogservice.dto.BrandDto;
import java.util.List;

public interface BrandService {
    BrandDto createBrand(BrandDto brandDto);
    List<BrandDto> getAllBrands();
    BrandDto getBrandById(Long id);
    BrandDto updateBrand(Long id, BrandDto brandDto);
    void deleteBrand(Long id);
}