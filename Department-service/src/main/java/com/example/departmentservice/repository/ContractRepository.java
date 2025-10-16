package com.example.departmentservice.repository;

import com.example.departmentservice.entity.Contract;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ContractRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<Contract> findByEmployeeId(Long employeeId) {
        String sql = "SELECT * FROM contracts WHERE employee_id=?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Contract c = new Contract();
            c.setId(rs.getLong("id"));
            c.setStartDate(rs.getDate("start_date").toLocalDate());
            c.setEndDate(rs.getDate("end_date").toLocalDate());
            c.setStatus(rs.getString("status"));
            return c;
        }, employeeId);
    }
    public List<Contract> findAll() {
        String sql = "SELECT * FROM contracts";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Contract c = new Contract();
            c.setId(rs.getLong("id"));
            c.setStartDate(rs.getDate("start_date").toLocalDate());
            c.setEndDate(rs.getDate("end_date").toLocalDate());
            c.setStatus(rs.getString("status"));
            return c;
        });
    }


    public int create(Contract c) {
        String sql = "INSERT INTO contracts(employee_id, contract_type, start_date, end_date, status) VALUES (?,?,?,?,?)";
        return jdbcTemplate.update(sql, c.getEmployee().getId(),
                c.getStartDate(), c.getEndDate(), c.getStatus());
    }

    public int update(Contract c) {
        String sql = "UPDATE contracts SET contract_type=?, start_date=?, end_date=?, status=? WHERE id=?";
        return jdbcTemplate.update(sql, c.getStartDate(),
                c.getEndDate(), c.getStatus(), c.getId());
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM contracts WHERE id=?", id);
    }
}
