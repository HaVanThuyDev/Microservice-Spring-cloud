package com.example.departmentservice.repository;

import com.example.departmentservice.entity.DynamicQueryConfig;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class DynamicQueryConfigRepository {

    private final JdbcTemplate jdbcTemplate;

    public DynamicQueryConfigRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<DynamicQueryConfig> findByConfigCode(String configCode) {
        String sql = "SELECT id, config_code, table_name, select_columns, conditions, order_by, is_paginated " +
                "FROM dynamic_query_config WHERE config_code = ?";
        return jdbcTemplate.query(sql, new Object[]{configCode}, rs -> {
            if (rs.next()) {
                DynamicQueryConfig config = new DynamicQueryConfig();
                config.setId(rs.getLong("id"));
                config.setConfigCode(rs.getString("config_code"));
                config.setTableName(rs.getString("table_name"));
                config.setSelectColumns(rs.getString("select_columns"));
                config.setConditions(rs.getString("conditions"));
                config.setOrderBy(rs.getString("order_by"));
                config.setPaginated(rs.getBoolean("is_paginated"));
                return Optional.of(config);
            }
            return Optional.empty();
        });
    }

    public List<String> findAllTableNames() {
        String sql = "SELECT DISTINCT table_name FROM dynamic_query_config";
        return jdbcTemplate.queryForList(sql, String.class);
    }
}