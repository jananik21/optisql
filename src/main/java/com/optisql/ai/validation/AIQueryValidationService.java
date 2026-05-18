package com.optisql.ai.validation;

import com.optisql.ai.dto.ValidationResult;
import com.optisql.exception.ExecutionPlanException;
import com.optisql.exception.SqlParseException;
import com.optisql.parser.ParsedQueryParsingService;
import com.optisql.plan.ExecutionPlanService;
import com.optisql.validator.QuerySafetyValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AIQueryValidationService {

    private static final Logger log = LoggerFactory.getLogger(AIQueryValidationService.class);

    private final QuerySafetyValidator querySafetyValidator;
    private final ParsedQueryParsingService parsedQueryParsingService;
    private final ExecutionPlanService executionPlanService;

    public AIQueryValidationService(
            QuerySafetyValidator querySafetyValidator,
            ParsedQueryParsingService parsedQueryParsingService,
            ExecutionPlanService executionPlanService) {
        this.querySafetyValidator = querySafetyValidator;
        this.parsedQueryParsingService = parsedQueryParsingService;
        this.executionPlanService = executionPlanService;
    }

    /**
     * Validates AI-generated SQL: read-only safety, parseability, optional EXPLAIN check.
     */
    public ValidationResult validate(String sql, boolean runExplain) {
        if (sql == null || sql.isBlank()) {
            return ValidationResult.failure("Optimized query is empty");
        }
        try {
            querySafetyValidator.validate(sql);
            parsedQueryParsingService.parseStructured(sql);
        } catch (Exception e) {
            log.warn("AI query validation failed (safety/parse): {}", e.getMessage());
            return ValidationResult.failure(e.getMessage());
        }

        if (!runExplain || !executionPlanService.isSupported(executionPlanService.getDefaultDialect())) {
            return ValidationResult.success();
        }

        try {
            executionPlanService.explainAnalyzeJson(sql);
            return ValidationResult.success();
        } catch (ExecutionPlanException e) {
            if (e.isUndefinedRelation()) {
                log.debug(
                        "AI query EXPLAIN skipped (relation missing in explain DB); accepting optimized SQL: {}",
                        e.getMessage());
                return ValidationResult.success();
            }
            log.warn("AI query EXPLAIN validation failed: {}", e.getMessage());
            return ValidationResult.failure("EXPLAIN validation failed: " + e.getMessage());
        } catch (SqlParseException e) {
            log.warn("AI query EXPLAIN validation failed: {}", e.getMessage());
            return ValidationResult.failure("EXPLAIN validation failed: " + e.getMessage());
        }
    }
}
