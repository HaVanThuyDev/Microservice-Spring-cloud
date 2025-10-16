package com.example.departmentservice.repository;

import com.example.departmentservice.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@RequiredArgsConstructor

public class ProductRepository {
    private final JdbcTemplate jdbcTemplate;
//    public List<Product> findAll() {
//        String sql = "SELECT * FROM product WHERE id=?";
//        return jdbcTemplate.query(sql,(rs,rowNum)->{
//            Product products = new Product();
//            products.setId(rs.getLong("id"));
//            products.setId(rs.getLong("employee_id"));
//            products.setPrice(rs.getBigDecimal());
//
//        });
//    }
}
