package com.example.departmentservice.repository;

import com.example.departmentservice.entity.Contract;
import com.example.departmentservice.entity.Employee;
import com.example.departmentservice.entity.Department;
import com.example.departmentservice.entity.Insurance;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class EmployeeRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<Employee> findAllWithDepartment() {
        String sql = """
    SELECT e.id as emp_id, e.full_name, e.email, e.status as emp_status,
           d.id as dept_id, d.code as dept_code, d.name as dept_name,
           c.id as contract_id, c.salary as contract_salary,
           i.id as insurance_id, i.insurance_number, i.provider as insurance_provider
    FROM employees e
    LEFT JOIN departments d ON e.department_id = d.id
    LEFT JOIN contracts c ON e.id = c.employee_id
    LEFT JOIN insurances i ON e.id = i.employee_id
    ORDER BY e.id
""";


        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Employee e = new Employee();
            e.setId(rs.getLong("emp_id"));
            e.setFullName(rs.getString("full_name"));
            e.setEmail(rs.getString("email"));
            e.setStatus(rs.getString("emp_status"));

            Long deptId = rs.getObject("dept_id", Long.class);
            if (deptId != null) {
                Department d = new Department();
                d.setId(deptId);
                d.setCode(rs.getString("dept_code"));
                d.setName(rs.getString("dept_name"));
                e.setDepartment(d);
            }
            Long contractId = rs.getObject("contract_id", Long.class);
            if (contractId != null) {
                Contract c = new Contract();
                c.setId(contractId);
                c.setSalary(rs.getBigDecimal("contract_salary"));
                c.setEmployee(e);
                e.getContracts().add(c);
            }
            Long insuranceId = rs.getObject("insurance_id", Long.class);
            if (insuranceId != null) {
                Insurance i = new Insurance();
                i.setId(insuranceId);
                i.setInsuranceNumber(rs.getString("insurance_number"));
                i.setProvider(rs.getString("insurance_provider"));
                i.setEmployee(e);
                e.getInsurances().add(i);
            }

            return e;
        });
    }

    public int create(Employee e) {
        String sql = "INSERT INTO employees(full_name, email, department_id, status) VALUES (?,?,?,?)";
        return jdbcTemplate.update(sql, e.getFullName(), e.getEmail(),
                e.getDepartment() != null ? e.getDepartment().getId() : null,
                e.getStatus());
    }

    public int update(Employee e) {
        String sql = "UPDATE employees SET full_name=?, email=?, department_id=?, status=? WHERE id=?";
        return jdbcTemplate.update(sql, e.getFullName(), e.getEmail(),
                e.getDepartment() != null ? e.getDepartment().getId() : null,
                e.getStatus(), e.getId());
    }

    public int delete(Long id) {
        Integer contracts = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM contracts WHERE employee_id=?",
                Integer.class, id
        );
        Integer insurances = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM insurances WHERE employee_id=?",
                Integer.class, id
        );

        if ((contracts != null && contracts > 0) || (insurances != null && insurances > 0)) {
            throw new RuntimeException("Cannot delete employee, still has contracts or insurances");
        }

        return jdbcTemplate.update("DELETE FROM employees WHERE id=?", id);
    }
    public List <Employee> SearchByname (String name) {
        String sql= "SELECT * FROM employees WHERE full_name LIKE ?";
        return jdbcTemplate.query(sql, new Object[]{name},
        (rs,rowNum)->{
            Employee e = new Employee();
            e.setId(rs.getLong("id"));
            e.setFullName(rs.getString("full_name"));
            e.setEmail(rs.getString("email"));
            e.setStatus(rs.getString("status"));
            return e;
        }
        );
    }
}
