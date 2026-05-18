package com.optisql.optimizer;

import java.util.List;

public record SqlOptimizationPlan(String optimizedSql, List<String> suggestions) {
}
