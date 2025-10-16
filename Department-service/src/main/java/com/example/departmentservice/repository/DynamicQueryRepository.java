package com.example.departmentservice.repository;

import com.example.departmentservice.entity.DynamicQueryConfig;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class DynamicQueryRepository {

    private final JdbcTemplate jdbcTemplate;

    public DynamicQueryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> executeDynamicQuery(DynamicQueryConfig config, int page, int size) {
        StringBuilder sql = new StringBuilder("SELECT ");
        sql.append(config.getSelectColumns())
                .append(" FROM ")
                .append(config.getTableName());

        if (config.getConditions() != null && !config.getConditions().isBlank()) {
            sql.append(" WHERE ").append(config.getConditions());
        }

        if (config.getOrderBy() != null && !config.getOrderBy().isBlank()) {
            sql.append(" ORDER BY ").append(config.getOrderBy());
        }
        if (Boolean.TRUE.equals(config.isPaginated())) {
            int offset = page * size;
            sql.append(" LIMIT ").append(size).append(" OFFSET ").append(offset);
        }

        return jdbcTemplate.queryForList(sql.toString());
    }
}
