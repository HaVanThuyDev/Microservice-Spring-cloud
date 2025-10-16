package com.example.departmentservice.repository;

import com.example.departmentservice.entity.Department;
import com.example.departmentservice.entity.Employee;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class DepartmentRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Department> departmentRowMapper = (rs, rowNum) -> {
        Department d = new Department();
        d.setId(rs.getLong("id"));
        d.setCode(rs.getString("code"));
        d.setName(rs.getString("name"));
        d.setStatus(rs.getString("status"));
        return d;
    };

    public List<Department> findAllWithEmployees() {
        String sql = """
        SELECT d.id as dept_id, d.code, d.name, d.status,
               e.id as emp_id, e.full_name
        FROM departments d
        LEFT JOIN employees e ON d.id = e.department_id
        ORDER BY d.id, e.id
    """;

        Map<Long, Department> deptMap = new LinkedHashMap<>();

        jdbcTemplate.query(sql, (ResultSet rs) -> {
            Long deptId = rs.getLong("dept_id");

            Department dept = deptMap.computeIfAbsent(deptId, id -> {
                Department newDept = new Department();
                newDept.setId(id);
                newDept.setCode(getSafeString(rs, "code"));
                newDept.setName(getSafeString(rs, "name"));
                newDept.setStatus(getSafeString(rs, "status"));
                newDept.setEmployees(new ArrayList<>());
                return newDept;
            });

            Long empId = rs.getLong("emp_id");
            if (empId != 0) {
                Employee e = new Employee();
                e.setId(empId);
                e.setFullName(getSafeString(rs, "full_name"));
                dept.getEmployees().add(e);
            }
        });

        return new ArrayList<>(deptMap.values());
    }


    public int create(Department d) {
        String sql = "INSERT INTO departments(code, name, status) VALUES (?, ?, ?)";
        return jdbcTemplate.update(sql, d.getCode(), d.getName(), d.getStatus());
    }

    public int update(Department d) {
        String sql = "UPDATE departments SET code=?, name=?, status=? WHERE id=?";
        return jdbcTemplate.update(sql, d.getCode(), d.getName(), d.getStatus(), d.getId());
    }

    public int delete(Long id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employees WHERE department_id=?",
                Integer.class, id
        );
        if (count != null && count > 0) {
            throw new RuntimeException("Cannot delete department, still has employees");
        }
        return jdbcTemplate.update("DELETE FROM departments WHERE id=?", id);
    }

    public Department findById(Long id) {
        String sql = "SELECT * FROM departments WHERE id=?";
        try {
            return jdbcTemplate.queryForObject(sql, departmentRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null; // không tìm thấy thì trả về null
        }
    }

    // helper để tránh NullPointer
    private String getSafeString(ResultSet rs, String column) {
        try {
            return rs.getString(column);
        } catch (SQLException e) {
            return null;
        }
    }
}
