package com.optisql.ai.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.optisql.exception.ExecutionPlanException;
import com.optisql.parser.ParsedQueryParsingService;
import com.optisql.parser.StructuredSqlParse;
import com.optisql.plan.ExecutionPlanDialect;
import com.optisql.plan.ExecutionPlanService;
import com.optisql.validator.QuerySafetyValidator;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AIQueryValidationServiceTest {

    @Mock
    private QuerySafetyValidator querySafetyValidator;

    @Mock
    private ParsedQueryParsingService parsedQueryParsingService;

    @Mock
    private ExecutionPlanService executionPlanService;

    @Mock
    private StructuredSqlParse structuredSqlParse;

    private AIQueryValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new AIQueryValidationService(
                querySafetyValidator, parsedQueryParsingService, executionPlanService);
    }

    @Test
    void validate_acceptsOptimizedSqlWhenExplainDbMissingRelation() throws Exception {
        when(executionPlanService.getDefaultDialect()).thenReturn(ExecutionPlanDialect.POSTGRESQL);
        when(executionPlanService.isSupported(ExecutionPlanDialect.POSTGRESQL)).thenReturn(true);
        when(parsedQueryParsingService.parseStructured(anyString())).thenReturn(structuredSqlParse);
        SQLException sql = new SQLException("relation \"missing\" does not exist", "42P01");
        when(executionPlanService.explainAnalyzeJson(anyString()))
                .thenThrow(new ExecutionPlanException("table not in explain DB", sql));

        var result = validationService.validate("SELECT 1 FROM missing", true);

        assertThat(result.valid()).isTrue();
        verify(querySafetyValidator).validate("SELECT 1 FROM missing");
    }
}
