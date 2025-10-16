package com.example.departmentservice.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class DynamicCrudRepository {

    private final JdbcTemplate jdbcTemplate;

    public DynamicCrudRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    public List<Map<String, Object>> findDynamicData(String sql, Object[] params) {
        return jdbcTemplate.queryForList(sql, params);
    }
    public Map<String, Object> insert(String tableName, Map<String, Object> data) {
        List<String> columns = new ArrayList<>(data.keySet());
        List<Object> values = new ArrayList<>(data.values());
        String columnNames = String.join(", ", columns);
        String valuePlaceholders = String.join(", ", java.util.Collections.nCopies(columns.size(), "?"));

        String sql = String.format("INSERT INTO %s (%s) VALUES (%s)", tableName, columnNames, valuePlaceholders);

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < values.size(); i++) {
                ps.setObject(i + 1, values.get(i));
            }
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            data.put("id", keyHolder.getKey());
        }
        return data;
    }
    public int update(String tableName, Object id, Map<String, Object> data) {
        List<String> columns = new ArrayList<>();
        List<Object> values = new ArrayList<>();

        for (Map.Entry<String, Object> entry : data.entrySet()) {
            columns.add(entry.getKey() + " = ?");
            values.add(entry.getValue());
        }
        values.add(id);
        String setClause = String.join(", ", columns);
        String sql = String.format("UPDATE %s SET %s WHERE id = ?", tableName, setClause);

        return jdbcTemplate.update(sql, values.toArray());
    }
    public int delete(String tableName, Object id) {
        String sql = String.format("DELETE FROM %s WHERE id = ?", tableName);
        return jdbcTemplate.update(sql, id);
    }
}