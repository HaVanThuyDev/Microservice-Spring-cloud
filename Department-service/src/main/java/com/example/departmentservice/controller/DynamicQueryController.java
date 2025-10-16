package com.example.departmentservice.controller;

import com.example.departmentservice.service.DynamicQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/dynamic-api")
public class DynamicQueryController {
    private final DynamicQueryService dynamicQueryService;

    public DynamicQueryController(DynamicQueryService dynamicQueryService) {
        this.dynamicQueryService = dynamicQueryService;
    }
    @GetMapping("/{configCode}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getList(
            @PathVariable String configCode,
            @RequestParam(required = false) Map<String, Object> params) {
        try {
            Object result = dynamicQueryService.executeQuery(configCode, params != null ? params : Map.of());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
    @PostMapping("/{configCode}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(
            @PathVariable String configCode,
            @RequestBody Map<String, Object> params) {
        try {
            Object result = dynamicQueryService.executeQuery(configCode, params);
            int rows = (result instanceof Map && ((Map<?, ?>) result).get("rowsAffected") != null)
                    ? (Integer) ((Map<?, ?>) result).get("rowsAffected") : 0;

            return ResponseEntity.ok(Map.of(
                    "success", rows > 0,
                    "message", rows > 0 ? "added successfully" : "New add failed"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
    @PutMapping("/{configCode}/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(
            @PathVariable String configCode,
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        try {
            params.put("id", id);
            Object result = dynamicQueryService.executeQuery(configCode, params);
            int rows = (result instanceof Map && ((Map<?, ?>) result).get("rowsAffected") != null)
                    ? (Integer) ((Map<?, ?>) result).get("rowsAffected") : 0;

            return ResponseEntity.ok(Map.of(
                    "success", rows > 0,
                    "message", rows > 0 ? "Update successfully" : "Update failed"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
    @DeleteMapping("/{configCode}/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(
            @PathVariable String configCode,
            @PathVariable Long id) {
        try {
            Object result = dynamicQueryService.executeQuery(configCode, Map.of("id", id));
            int rows = (result instanceof Map && ((Map<?, ?>) result).get("rowsAffected") != null)
                    ? (Integer) ((Map<?, ?>) result).get("rowsAffected") : 0;

            return ResponseEntity.ok(Map.of(
                    "success", rows > 0,
                    "message", rows > 0 ? "Delete successfully" : "Delete failed"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
}
