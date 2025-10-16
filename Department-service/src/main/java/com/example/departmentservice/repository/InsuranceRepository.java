package com.example.departmentservice.repository;

import com.example.departmentservice.entity.Insurance;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class InsuranceRepository {

    private final JdbcTemplate jdbcTemplate;


    public List<Insurance> findAll() {
        String sql = "SELECT * FROM insurances";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Insurance i = new Insurance();
            i.setId(rs.getLong("id"));
            i.setInsuranceNumber(rs.getString("insurance_number"));
            i.setProvider(rs.getString("provider"));
            i.setValidUntil(rs.getDate("valid_until") != null ? rs.getDate("valid_until").toLocalDate() : null);
            i.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
            return i;
        });
    }


    public int create(Insurance i) {
        String sql = "INSERT INTO insurances(employee_id, insurance_number, provider, valid_until) VALUES (?,?,?,?)";
        return jdbcTemplate.update(sql,
                i.getEmployee().getId(),
                i.getInsuranceNumber(),
                i.getProvider(),
                i.getValidUntil());
    }

    public int update(Insurance i) {
        String sql = "UPDATE insurances SET insurance_number=?, provider=?, valid_until=? WHERE id=?";
        return jdbcTemplate.update(sql,
                i.getInsuranceNumber(),
                i.getProvider(),
                i.getValidUntil(),
                i.getId());
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM insurances WHERE id=?", id);
    }
}

