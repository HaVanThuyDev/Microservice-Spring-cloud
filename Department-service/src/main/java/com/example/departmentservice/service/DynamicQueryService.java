package com.example.departmentservice.service;

import com.example.departmentservice.entity.DynamicQueryConfig;
import com.example.departmentservice.repository.DynamicQueryConfigRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DynamicQueryService {

    private final JdbcTemplate jdbcTemplate;
    private final DynamicQueryConfigRepository configRepo;

    public DynamicQueryService(JdbcTemplate jdbcTemplate, DynamicQueryConfigRepository configRepo) {
        this.jdbcTemplate = jdbcTemplate;
        this.configRepo = configRepo;
    }

    public Object executeQuery(String configCode, Map<String, Object> params) {
        DynamicQueryConfig config = configRepo.findByConfigCode(configCode)
                .orElseThrow(() -> new IllegalArgumentException("ConfigCode '" + configCode + "' không tồn tại."));

        if (configCode.contains("LIST")) {
            return executeSelect(config, params);
        } else if (configCode.contains("CREATE")) {
            return Map.of("rowsAffected", executeInsert(config, params));
        } else if (configCode.contains("UPDATE")) {
            return Map.of("rowsAffected", executeUpdate(config, params));
        } else if (configCode.contains("DELETE")) {
            return Map.of("rowsAffected", executeDelete(config, params));
        } else {
            throw new RuntimeException("Unsupported configCode: " + configCode);
        }
    }
    private List<Map<String, Object>> executeSelect(DynamicQueryConfig config, Map<String, Object> params) {
        StringBuilder sql = new StringBuilder("SELECT ")
                .append(config.getSelectColumns())
                .append(" FROM ")
                .append(config.getTableName());

        if (config.getConditions() != null && !config.getConditions().isBlank()) {
            sql.append(" WHERE ").append(config.getConditions());
        }
        if (config.getOrderBy() != null && !config.getOrderBy().isBlank()) {
            sql.append(" ORDER BY ").append(config.getOrderBy());
        }

        return jdbcTemplate.queryForList(sql.toString());
    }
    private int executeInsert(DynamicQueryConfig config, Map<String, Object> params) {
        String[] cols = config.getSelectColumns().split(",");
        String colStr = Arrays.stream(cols).map(String::trim).collect(Collectors.joining(", "));
        String placeholders = Arrays.stream(cols).map(c -> "?").collect(Collectors.joining(", "));

        String sql = "INSERT INTO " + config.getTableName() +
                " (" + colStr + ") VALUES (" + placeholders + ")";

        Object[] values = Arrays.stream(cols).map(c -> params.get(c.trim())).toArray();
        return jdbcTemplate.update(sql, values);
    }
    private int executeUpdate(DynamicQueryConfig config, Map<String, Object> params) {
        String[] cols = config.getSelectColumns().split(",");
        String setClause = Arrays.stream(cols)
                .map(c -> c.trim() + " = ?")
                .collect(Collectors.joining(", "));

        String sql = "UPDATE " + config.getTableName() +
                " SET " + setClause +
                " WHERE " + config.getConditions();

        List<Object> values = Arrays.stream(cols).map(c -> params.get(c.trim())).collect(Collectors.toList());
        if (config.getConditions() != null && config.getConditions().contains("?")) {
            values.add(params.get("id"));
        }

        return jdbcTemplate.update(sql, values.toArray());
    }
    private int executeDelete(DynamicQueryConfig config, Map<String, Object> params) {
        String sql = "DELETE FROM " + config.getTableName() +
                " WHERE " + config.getConditions();
        return jdbcTemplate.update(sql, params.get("id"));
    }
}
