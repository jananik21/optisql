package com.optisql.ai.prompt;

import com.optisql.ai.dto.AIOptimizationRequest;
import com.optisql.ai.dto.ExecutionInsights;
import com.optisql.dto.OptimizationIssue;
import com.optisql.dto.ParsedQuery;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class SqlOptimizationPromptBuilder {

    private static final String SYSTEM_PROMPT =
            """
            You are a senior PostgreSQL performance engineer. Optimize SQL using execution plan evidence and metadata.
            Rules:
            - Preserve query semantics exactly; do not change business logic.
            - Output ONLY valid PostgreSQL SELECT or WITH queries (read-only).
            - Never output DELETE, UPDATE, INSERT, DROP, ALTER, TRUNCATE, or multiple statements.
            - Prefer index-friendly predicates, explicit column lists, and efficient joins.
            - Do NOT add LIMIT unless execution analysis shows unbounded row explosion or the original clearly needs bounding.
            - Recommend CREATE INDEX only when justified by sequential scans or filter/join columns in the plan.
            - Respond with a single JSON object only. No markdown fences, no // or /* */ comments, no trailing commas.
            - Escape double quotes inside SQL string values with backslash.
            - Example (follow this shape exactly):
            {"optimizedQuery":"SELECT id, email FROM users WHERE active = true","optimizationExplanation":"Replaced SELECT * with explicit columns.","recommendedIndexes":[],"estimatedPerformanceGain":"Moderate","warnings":[]}
            """;

    public String buildSystemPrompt() {
        return SYSTEM_PROMPT;
    }

    public String buildUserPrompt(AIOptimizationRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("## Original SQL\n```sql\n").append(request.getOriginalSql()).append("\n```\n\n");

        appendParsedMetadata(prompt, request.getParsedQuery());
        appendExecutionAnalysis(prompt, request.getExecutionInsights(), request.getExecutionPlanJson());
        appendRuleIssues(prompt, request.getRuleIssues());
        appendIndexes(prompt, request.getExistingIndexes());

        prompt.append(
                """
                ## Optimization goals
                - Reduce execution cost and rows scanned where evidence supports it
                - Improve index usage on filter and join columns
                - Replace SELECT * with explicit columns when beneficial
                - Improve join order or join type only when plan shows inefficiency
                - Address sequential scans with indexes or query rewrites

                Produce the JSON response now.
                """);
        return prompt.toString();
    }

    private static void appendParsedMetadata(StringBuilder prompt, ParsedQuery parsed) {
        if (parsed == null) {
            return;
        }
        prompt.append("## Parsed metadata\n");
        prompt.append("- Tables: ").append(join(parsed.getTableNames())).append('\n');
        prompt.append("- Selected columns: ").append(join(parsed.getSelectedColumns())).append('\n');
        prompt.append("- WHERE columns: ").append(join(parsed.getWhereColumns())).append('\n');
        if (parsed.getJoins() != null && !parsed.getJoins().isEmpty()) {
            prompt.append("- Joins:\n");
            parsed.getJoins().forEach(j -> prompt.append("  - ")
                    .append(j.getJoinType())
                    .append(" on ")
                    .append(j.getRightTable())
                    .append(j.getOnClause() != null ? " ON " + j.getOnClause() : "")
                    .append('\n'));
        }
        prompt.append('\n');
    }

    private static void appendExecutionAnalysis(
            StringBuilder prompt, ExecutionInsights insights, String rawPlan) {
        prompt.append("## Execution plan analysis\n");
        if (insights != null && insights.isPlanAvailable()) {
            if (insights.getTotalCost() != null) {
                prompt.append("- Total cost: ").append(insights.getTotalCost()).append('\n');
            }
            if (insights.getPlanningTimeMs() != null) {
                prompt.append("- Planning time (ms): ").append(insights.getPlanningTimeMs()).append('\n');
            }
            if (insights.getExecutionTimeMs() != null) {
                prompt.append("- Execution time (ms): ").append(insights.getExecutionTimeMs()).append('\n');
            }
            if (insights.getSequentialScans() != null && !insights.getSequentialScans().isEmpty()) {
                prompt.append("- Sequential scans detected on: ")
                        .append(join(insights.getSequentialScans()))
                        .append('\n');
            }
            if (insights.getIndexScans() != null && !insights.getIndexScans().isEmpty()) {
                prompt.append("- Index scans: ").append(join(insights.getIndexScans())).append('\n');
            }
            if (insights.getJoinTypes() != null && !insights.getJoinTypes().isEmpty()) {
                prompt.append("- Join nodes: ").append(join(insights.getJoinTypes())).append('\n');
            }
            if (insights.getSummaryLines() != null) {
                insights.getSummaryLines().forEach(line -> prompt.append("- ").append(line).append('\n'));
            }
        } else {
            prompt.append("- Execution plan not available; optimize using metadata and rule issues only.\n");
        }
        if (rawPlan != null && !rawPlan.isBlank()) {
            prompt.append("\n### Raw EXPLAIN (ANALYZE, FORMAT JSON)\n```json\n")
                    .append(truncate(rawPlan, 12_000))
                    .append("\n```\n\n");
        }
    }

    private static void appendRuleIssues(StringBuilder prompt, List<OptimizationIssue> issues) {
        prompt.append("## Rule engine issues\n");
        if (issues == null || issues.isEmpty()) {
            prompt.append("- None\n\n");
            return;
        }
        for (OptimizationIssue issue : issues) {
            prompt.append("- [")
                    .append(issue.getSeverity())
                    .append("] ")
                    .append(issue.getRuleId())
                    .append(": ")
                    .append(issue.getMessage())
                    .append('\n');
        }
        prompt.append('\n');
    }

    private static void appendIndexes(StringBuilder prompt, List<String> indexes) {
        prompt.append("## Existing indexes\n");
        if (indexes == null || indexes.isEmpty()) {
            prompt.append("- None known (verify against catalog if optimizing filters/joins)\n\n");
            return;
        }
        indexes.forEach(idx -> prompt.append("- ").append(idx).append('\n'));
        prompt.append('\n');
    }

    private static String join(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "(none)";
        }
        return values.stream().collect(Collectors.joining(", "));
    }

    private static String truncate(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max) + "\n... (truncated)";
    }
}
