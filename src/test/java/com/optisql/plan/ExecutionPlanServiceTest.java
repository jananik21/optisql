package com.optisql.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.optisql.config.OptisqlExplainProperties;
import com.optisql.exception.ExecutionPlanException;
import com.optisql.exception.UnsafeSqlQueryException;
import com.optisql.validator.QuerySafetyValidator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExecutionPlanServiceTest {

    @Mock
    private QuerySafetyValidator querySafetyValidator;

    @Mock
    private ExecutionPlanProvider postgresqlProvider;

    private ExecutionPlanService executionPlanService;

    @BeforeEach
    void setUp() {
        when(postgresqlProvider.getDialect()).thenReturn(ExecutionPlanDialect.POSTGRESQL);
        OptisqlExplainProperties properties = new OptisqlExplainProperties();
        properties.setQueryTimeoutSeconds(15);
        properties.setDefaultDialect(ExecutionPlanDialect.POSTGRESQL);
        executionPlanService = new ExecutionPlanService(
                querySafetyValidator, properties, List.of(postgresqlProvider));
    }

    @Test
    void explainAnalyzeJson_validatesThenDelegates() {
        String sql = "SELECT id FROM users";
        when(postgresqlProvider.explainAnalyzeJson(sql)).thenReturn("[{\"Plan\":{}}]");

        String plan = executionPlanService.explainAnalyzeJson(sql);

        assertEquals("[{\"Plan\":{}}]", plan);
        verify(querySafetyValidator).validate(sql);
        verify(postgresqlProvider).explainAnalyzeJson(sql);
    }

    @Test
    void explainAnalyzeJson_throwsWhenDialectUnavailable() {
        assertThrows(
                ExecutionPlanException.class,
                () -> executionPlanService.explainAnalyzeJson("SELECT 1", ExecutionPlanDialect.MYSQL));
    }

    @Test
    void explainAnalyzeJson_propagatesUnsafeQuery() {
        String sql = "DELETE FROM users";
        org.mockito.Mockito.doThrow(new UnsafeSqlQueryException("blocked"))
                .when(querySafetyValidator)
                .validate(sql);

        assertThrows(UnsafeSqlQueryException.class, () -> executionPlanService.explainAnalyzeJson(sql));
    }
}
