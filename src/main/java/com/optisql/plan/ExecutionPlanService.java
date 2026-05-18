package com.optisql.plan;

import com.optisql.config.OptisqlExplainProperties;
import com.optisql.exception.ExecutionPlanException;
import com.optisql.validator.QuerySafetyValidator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ExecutionPlanService {

    private final QuerySafetyValidator querySafetyValidator;
    private final OptisqlExplainProperties explainProperties;
    private final Map<ExecutionPlanDialect, ExecutionPlanProvider> providers;

    public ExecutionPlanService(
            QuerySafetyValidator querySafetyValidator,
            OptisqlExplainProperties explainProperties,
            List<ExecutionPlanProvider> providerList) {
        this.querySafetyValidator = querySafetyValidator;
        this.explainProperties = explainProperties;
        this.providers = new EnumMap<>(ExecutionPlanDialect.class);
        for (ExecutionPlanProvider provider : providerList) {
            this.providers.put(provider.getDialect(), provider);
        }
    }

    /**
     * Obtains an analyzed JSON execution plan using the configured default dialect.
     */
    public String explainAnalyzeJson(String sql) {
        return explainAnalyzeJson(sql, explainProperties.getDefaultDialect());
    }

    /**
     * Obtains an analyzed JSON execution plan for the given dialect after read-only safety validation.
     */
    public String explainAnalyzeJson(String sql, ExecutionPlanDialect dialect) {
        querySafetyValidator.validate(sql);
        ExecutionPlanProvider provider = resolveProvider(dialect);
        return provider.explainAnalyzeJson(sql);
    }

    public boolean isSupported(ExecutionPlanDialect dialect) {
        return providers.containsKey(dialect);
    }

    public ExecutionPlanDialect getDefaultDialect() {
        return explainProperties.getDefaultDialect();
    }

    public int getQueryTimeoutSeconds() {
        return explainProperties.getQueryTimeoutSeconds();
    }

    private ExecutionPlanProvider resolveProvider(ExecutionPlanDialect dialect) {
        ExecutionPlanProvider provider = providers.get(dialect);
        if (provider == null) {
            throw new ExecutionPlanException(
                    "Execution plan provider not available for dialect " + dialect
                            + ". Enable the corresponding datasource configuration.");
        }
        return provider;
    }
}
