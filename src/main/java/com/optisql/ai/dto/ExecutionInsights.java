package com.optisql.ai.dto;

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
public class ExecutionInsights {

    private boolean planAvailable;
    private Double totalCost;
    private Double planningTimeMs;
    private Double executionTimeMs;
    private List<String> sequentialScans;
    private List<String> indexScans;
    private List<String> joinTypes;
    private List<String> summaryLines;
    private String rawPlanJson;
    /** Set when {@link #planAvailable} is false. */
    private PlanUnavailableCode unavailableCode;
    private String unavailableReason;
}
