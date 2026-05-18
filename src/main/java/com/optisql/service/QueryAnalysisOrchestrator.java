package com.optisql.service;

import com.optisql.ai.config.OptisqlAiProperties;
import com.optisql.analyzer.benchmark.BenchmarkEngine;
import com.optisql.analyzer.benchmark.dto.BenchmarkResult;
import com.optisql.ai.dto.AIOptimizationRequest;
import com.optisql.ai.dto.AIOptimizationResponse;
import com.optisql.ai.dto.ExecutionInsights;
import com.optisql.ai.dto.PlanUnavailableCode;
import com.optisql.ai.dto.ValidationResult;
import com.optisql.ai.dto.ValidationStatus;
import com.optisql.ai.service.AIQueryOptimizationService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import com.optisql.ai.service.DatabaseIndexMetadataService;
import com.optisql.ai.service.ExecutionPlanInsightsExtractor;
import com.optisql.ai.validation.AIQueryValidationService;
import com.optisql.dto.OptimizationIssue;
import com.optisql.dto.QueryAnalysisResponse;
import com.optisql.dto.QueryIssue;
import com.optisql.exception.AiOptimizationException;
import com.optisql.exception.ExecutionPlanException;
import com.optisql.parser.ParsedQueryParsingService;
import com.optisql.parser.StructuredSqlParse;
import com.optisql.plan.ExecutionPlanService;
import com.optisql.optimizer.RuleBasedSqlOptimizationEngine;
import com.optisql.rewrite.QueryRewriteService;
import com.optisql.validator.QuerySafetyValidator;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class QueryAnalysisOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(QueryAnalysisOrchestrator.class);

    private final QuerySafetyValidator querySafetyValidator;
    private final ParsedQueryParsingService parsedQueryParsingService;
    private final RuleBasedSqlOptimizationEngine optimizationEngine;
    private final QueryRewriteService queryRewriteService;
    private final ExecutionPlanService executionPlanService;
    private final ExecutionPlanInsightsExtractor executionPlanInsightsExtractor;
    private final DatabaseIndexMetadataService indexMetadataService;
    private final AIQueryOptimizationService aiQueryOptimizationService;
    private final AIQueryValidationService aiQueryValidationService;
    private final OptisqlAiProperties aiProperties;
    private final ObjectProvider<ChatModel> chatModelProvider;
    private final BenchmarkEngine benchmarkEngine;

    public QueryAnalysisOrchestrator(
            QuerySafetyValidator querySafetyValidator,
            ParsedQueryParsingService parsedQueryParsingService,
            RuleBasedSqlOptimizationEngine optimizationEngine,
            QueryRewriteService queryRewriteService,
            ExecutionPlanService executionPlanService,
            ExecutionPlanInsightsExtractor executionPlanInsightsExtractor,
            DatabaseIndexMetadataService indexMetadataService,
            AIQueryOptimizationService aiQueryOptimizationService,
            AIQueryValidationService aiQueryValidationService,
            OptisqlAiProperties aiProperties,
            ObjectProvider<ChatModel> chatModelProvider,
            BenchmarkEngine benchmarkEngine) {
        this.querySafetyValidator = querySafetyValidator;
        this.parsedQueryParsingService = parsedQueryParsingService;
        this.optimizationEngine = optimizationEngine;
        this.queryRewriteService = queryRewriteService;
        this.executionPlanService = executionPlanService;
        this.executionPlanInsightsExtractor = executionPlanInsightsExtractor;
        this.indexMetadataService = indexMetadataService;
        this.aiQueryOptimizationService = aiQueryOptimizationService;
        this.aiQueryValidationService = aiQueryValidationService;
        this.aiProperties = aiProperties;
        this.chatModelProvider = chatModelProvider;
        this.benchmarkEngine = benchmarkEngine;
    }

    public QueryAnalysisResponse analyze(String query) {
        String q = Objects.requireNonNullElse(query, "").trim();
        querySafetyValidator.validate(q);

        StructuredSqlParse structured = parsedQueryParsingService.parseStructured(q);
        List<OptimizationIssue> ruleFindings = optimizationEngine.evaluate(q);
        List<QueryIssue> issues = ruleFindings.stream().map(this::toQueryIssue).toList();
        int score = computeScore(ruleFindings);

        String ruleBasedOptimized = queryRewriteService.rewrite(q);
        ExecutionInsights insights = fetchExecutionInsights(q);
        List<String> indexes = indexMetadataService.fetchIndexesForTables(
                structured.parsedQuery().getTableNames());

        ValidationStatus validationStatus = ValidationStatus.SKIPPED;
        String aiOptimizedQuery = null;
        String explanation = null;
        List<String> recommendedIndexes = List.of();

        if (aiQueryOptimizationService.isAvailable() && aiProperties.enabled()) {
            try {
                AIOptimizationRequest aiRequest = AIOptimizationRequest.builder()
                        .originalSql(q)
                        .parsedQuery(structured.parsedQuery())
                        .executionPlanJson(insights.getRawPlanJson())
                        .executionInsights(insights)
                        .ruleIssues(ruleFindings)
                        .existingIndexes(indexes)
                        .build();

                AIOptimizationResponse aiResponse = aiQueryOptimizationService.optimize(aiRequest);
                boolean explainEnabled = executionPlanService.isSupported(executionPlanService.getDefaultDialect());
                ValidationResult validation =
                        aiQueryValidationService.validate(aiResponse.getOptimizedQuery(), explainEnabled);

                if (validation.valid()) {
                    validationStatus = ValidationStatus.AI_OPTIMIZED;
                    aiOptimizedQuery = aiResponse.getOptimizedQuery();
                    explanation = aiResponse.getOptimizationExplanation();
                    recommendedIndexes = aiResponse.getRecommendedIndexes();
                    log.info("AI optimization validated successfully for query length={}", q.length());
                } else {
                    log.warn("AI optimization failed validation: {}", validation.message());
                    validationStatus = ValidationStatus.AI_FAILED_FALLBACK;
                    explanation = "AI suggestion rejected: " + validation.message();
                }
            } catch (AiOptimizationException e) {
                log.warn("AI optimization failed: {}", e.getMessage());
                validationStatus = ValidationStatus.AI_FAILED_FALLBACK;
                explanation = "AI unavailable: " + e.getMessage();
            }
        } else {
            validationStatus = ValidationStatus.RULE_BASED_FALLBACK;
            boolean chatModelUp = chatModelProvider.getIfAvailable() != null;
            explanation = !aiProperties.enabled()
                    ? "AI optimization disabled in configuration; using rule-based rewrite."
                    : chatModelUp
                            ? "AI optimization service not ready; check logs. Using rule-based rewrite."
                            : "Ollama ChatModel not available. Ensure Ollama is running, model "
                                    + "'deepseek-coder:latest' is pulled, and spring.ai.ollama.base-url is correct. "
                                    + "Using rule-based rewrite.";
        }

        if (validationStatus != ValidationStatus.AI_OPTIMIZED) {
            if (aiProperties.fallbackOnFailure()) {
                validationStatus = validationStatus == ValidationStatus.SKIPPED
                        ? ValidationStatus.RULE_BASED_FALLBACK
                        : validationStatus;
            }
        }

        String finalOptimized =
                aiOptimizedQuery != null && validationStatus == ValidationStatus.AI_OPTIMIZED
                        ? aiOptimizedQuery
                        : ruleBasedOptimized;

        BenchmarkResult benchmarkResult = runBenchmark(q, finalOptimized);

        return QueryAnalysisResponse.builder()
                .originalQuery(q)
                .issues(issues)
                .optimizedQuery(finalOptimized)
                .score(score)
                .aiOptimizedQuery(aiOptimizedQuery)
                .optimizationExplanation(explanation)
                .recommendedIndexes(recommendedIndexes)
                .executionInsights(insights)
                .validationStatus(validationStatus)
                .benchmarkResult(benchmarkResult)
                .build();
    }

    private BenchmarkResult runBenchmark(String originalSql, String optimizedSql) {
        try {
            return benchmarkEngine.compare(originalSql, optimizedSql);
        } catch (Exception e) {
            log.warn("Benchmark skipped: {}", e.getMessage());
            return BenchmarkResult.builder()
                    .available(false)
                    .summary("Benchmark skipped: " + e.getMessage())
                    .build();
        }
    }

    private ExecutionInsights fetchExecutionInsights(String sql) {
        if (!executionPlanService.isSupported(executionPlanService.getDefaultDialect())) {
            return executionPlanInsightsExtractor.unavailable(
                    PlanUnavailableCode.EXPLAIN_DISABLED,
                    "PostgreSQL EXPLAIN is not enabled. Set optisql.explain.postgresql.enabled=true and configure "
                            + "the JDBC URL for the database used for plans.");
        }
        try {
            String planJson = executionPlanService.explainAnalyzeJson(sql);
            return executionPlanInsightsExtractor.extract(planJson);
        } catch (ExecutionPlanException e) {
            if (e.isUndefinedRelation()) {
                log.debug("Execution plan skipped (relation missing in explain DB): {}", e.getMessage());
                return executionPlanInsightsExtractor.unavailable(PlanUnavailableCode.MISSING_RELATION, e.getMessage());
            }
            if (isExplainTimeout(e)) {
                log.info("Execution plan skipped (timeout): {}", e.getMessage());
                return executionPlanInsightsExtractor.unavailable(PlanUnavailableCode.TIMEOUT, e.getMessage());
            }
            log.info("Execution plan skipped: {}", e.getMessage());
            return executionPlanInsightsExtractor.unavailable(PlanUnavailableCode.ERROR, e.getMessage());
        }
    }

    private static boolean isExplainTimeout(ExecutionPlanException e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase().contains("timed out");
    }

    private QueryIssue toQueryIssue(OptimizationIssue finding) {
        return QueryIssue.builder()
                .severity(finding.getSeverity())
                .message("[" + finding.getRuleId() + "] " + finding.getMessage())
                .build();
    }

    private static int computeScore(List<OptimizationIssue> findings) {
        long warnings = findings.stream().filter(f -> f.getSeverity().name().equals("WARNING")).count();
        long infos = findings.stream().filter(f -> f.getSeverity().name().equals("INFO")).count();
        return Math.max(0, 100 - (int) warnings * 12 - (int) infos * 6);
    }
}
