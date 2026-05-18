package com.optisql.service;

import com.optisql.dto.OptimizeSqlRequest;
import com.optisql.dto.OptimizeSqlResponse;

public interface SqlOptimizationService {

    OptimizeSqlResponse optimize(OptimizeSqlRequest request);
}
