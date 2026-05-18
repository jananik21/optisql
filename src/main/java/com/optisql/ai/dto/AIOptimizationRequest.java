package com.optisql.ai.dto;

import com.optisql.dto.OptimizationIssue;
import com.optisql.dto.ParsedQuery;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIOptimizationRequest {

    private String originalSql;
    private ParsedQuery parsedQuery;
    private String executionPlanJson;
    private ExecutionInsights executionInsights;
    private List<OptimizationIssue> ruleIssues;
    private List<String> existingIndexes;
}
