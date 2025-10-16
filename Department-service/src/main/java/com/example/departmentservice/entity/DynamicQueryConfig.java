package com.example.departmentservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dynamic_query_config")
public class DynamicQueryConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_code", unique = true, nullable = false)
    private String configCode;

    @Column(name = "table_name", nullable = false)
    private String tableName;

    @Column(name = "select_columns", nullable = false, columnDefinition = "TEXT")
    private String selectColumns;

    @Column(name = "conditions", columnDefinition = "TEXT")
    private String conditions;

    @Column(name = "order_by")
    private String orderBy;

    @Column(name = "is_paginated")
    private boolean isPaginated = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConfigCode() { return configCode; }
    public void setConfigCode(String configCode) { this.configCode = configCode; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public String getSelectColumns() { return selectColumns; }
    public void setSelectColumns(String selectColumns) { this.selectColumns = selectColumns; }

    public String getConditions() { return conditions; }
    public void setConditions(String conditions) { this.conditions = conditions; }

    public String getOrderBy() { return orderBy; }
    public void setOrderBy(String orderBy) { this.orderBy = orderBy; }

    public boolean isPaginated() { return isPaginated; }
    public void setPaginated(boolean paginated) { isPaginated = paginated; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
