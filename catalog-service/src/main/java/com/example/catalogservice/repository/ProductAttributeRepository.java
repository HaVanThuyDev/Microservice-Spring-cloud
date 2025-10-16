package com.example.catalogservice.repository;

import com.example.catalogservice.entity.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {

    void deleteByProductId(Long productId);
}