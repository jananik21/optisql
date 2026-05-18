package com.optisql.controller;

import com.optisql.dto.OptimizeSqlRequest;
import com.optisql.dto.OptimizeSqlResponse;
import com.optisql.service.SqlOptimizationService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/sql", produces = MediaType.APPLICATION_JSON_VALUE)
public class SqlOptimizationController {

    private final SqlOptimizationService sqlOptimizationService;

    public SqlOptimizationController(SqlOptimizationService sqlOptimizationService) {
        this.sqlOptimizationService = sqlOptimizationService;
    }

    @PostMapping(path = "/optimize", consumes = MediaType.APPLICATION_JSON_VALUE)
    public OptimizeSqlResponse optimize(@Valid @RequestBody OptimizeSqlRequest request) {
        return sqlOptimizationService.optimize(request);
    }
}
