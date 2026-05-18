package com.optisql.ai.service;

import com.optisql.ai.dto.AIOptimizationRequest;
import com.optisql.ai.dto.AIOptimizationResponse;

public interface AIQueryOptimizationService {

    boolean isAvailable();

    AIOptimizationResponse optimize(AIOptimizationRequest request);
}
