package com.example.catalogservice.service.Impl;

import com.example.catalogservice.dto.*;
import com.example.catalogservice.entity.*;
import com.example.catalogservice.repository.*;
import com.example.catalogservice.service.ProductService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductAttributeRepository productAttributeRepository;

    @Override
    public ProductDto createProduct(ProductDto productDto) {
        productRepository.findBySku(productDto.getSku()).ifPresent(p -> {
            throw new IllegalArgumentException("Product with SKU '" + p.getSku() + "' already exists.");
        });

        Product product = new Product();
        mapDtoToEntity(productDto, product);

        Product savedProduct = productRepository.save(product);
        return mapEntityToDto(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));
        return mapEntityToDto(product);
    }

    @Override
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));

        mapDtoToEntity(productDto, existingProduct);

        Product updatedProduct = productRepository.save(existingProduct);
        return mapEntityToDto(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new EntityNotFoundException("Product not found with id: " + id);
        }
        productAttributeRepository.deleteByProductId(id);
        productRepository.deleteById(id);
    }

    private ProductDto mapEntityToDto(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setSku(product.getSku());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());

        // Map category
        if (product.getCategory() != null) {
            dto.setCategory(new CategoryDto(
                    product.getCategory().getId(),
                    product.getCategory().getCode(),
                    product.getCategory().getName(),
                    product.getCategory().getDescription()
            ));
        }

        // Map brand (full fields)
        if (product.getBrand() != null) {
            dto.setBrand(new BrandDto(
                    product.getBrand().getId(),
                    product.getBrand().getCode(),
                    product.getBrand().getName(),
                    product.getBrand().getLogoUrl(),
                    product.getBrand().getDescription()
            ));
        }

        // Map attributes
        if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
            Set<AttributeDto> attributeDtos = product.getAttributes().stream()
                    .map(attr -> new AttributeDto(
                            attr.getId(),
                            attr.getAttributeName(),
                            attr.getAttributeValue()
                    ))
                    .collect(Collectors.toSet());
            dto.setAttributes(attributeDtos);
        }

        return dto;
    }


    private void mapDtoToEntity(ProductDto dto, Product product) {
        Category category = categoryRepository.findById(dto.getCategory().getId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + dto.getCategory().getId()));

        Brand brand = brandRepository.findById(dto.getBrand().getId())
                .orElseThrow(() -> new EntityNotFoundException("Brand not found with id: " + dto.getBrand().getId()));
        product.setSku(dto.getSku());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(category);
        product.setBrand(brand);
        if (product.getAttributes() != null) {
            product.getAttributes().clear();
        } else {
            product.setAttributes(new HashSet<>());
        }

        if (dto.getAttributes() != null && !dto.getAttributes().isEmpty()) {
            Set<ProductAttribute> newAttributes = dto.getAttributes().stream()
                    .map(attrDto -> new ProductAttribute(null, attrDto.getAttributeName(), attrDto.getAttributeValue(), product))
                    .collect(Collectors.toSet());
            product.getAttributes().addAll(newAttributes);
        }
    }
}