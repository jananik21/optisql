package com.optisql.service;

import com.optisql.analyzer.SqlAnalysis;
import com.optisql.analyzer.SqlAnalyzer;
import com.optisql.config.OptisqlProperties;
import com.optisql.dto.OptimizeSqlRequest;
import com.optisql.dto.OptimizeSqlResponse;
import com.optisql.entity.OptimizationJob;
import com.optisql.exception.BusinessException;
import com.optisql.optimizer.SqlOptimizationPlan;
import com.optisql.optimizer.SqlOptimizer;
import com.optisql.parser.SqlAst;
import com.optisql.parser.SqlParser;
import com.optisql.repository.OptimizationJobRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SqlOptimizationServiceImpl implements SqlOptimizationService {

    private final SqlParser sqlParser;
    private final SqlAnalyzer sqlAnalyzer;
    private final SqlOptimizer sqlOptimizer;
    private final OptimizationJobRepository jobRepository;
    private final OptisqlProperties properties;

    public SqlOptimizationServiceImpl(
            SqlParser sqlParser,
            SqlAnalyzer sqlAnalyzer,
            SqlOptimizer sqlOptimizer,
            OptimizationJobRepository jobRepository,
            OptisqlProperties properties) {
        this.sqlParser = sqlParser;
        this.sqlAnalyzer = sqlAnalyzer;
        this.sqlOptimizer = sqlOptimizer;
        this.jobRepository = jobRepository;
        this.properties = properties;
    }

    @Override
    @Transactional
    public OptimizeSqlResponse optimize(OptimizeSqlRequest request) {
        String sql = request.sql();
        if (sql.length() > properties.maxSqlLengthChars()) {
            throw new BusinessException(
                    "SQL exceeds maximum length of " + properties.maxSqlLengthChars() + " characters");
        }

        SqlAst ast = sqlParser.parse(sql);
        SqlAnalysis analysis = sqlAnalyzer.analyze(ast);
        SqlOptimizationPlan plan = sqlOptimizer.optimize(ast, analysis);

        OptimizationJob job = new OptimizationJob();
        job.setOriginalSql(sql);
        job.setOptimizedSql(plan.optimizedSql());
        job.setStatus(OptimizationJob.JobStatus.COMPLETED);
        jobRepository.save(job);

        List<String> warnings = List.copyOf(analysis.warnings());
        List<String> suggestions = List.copyOf(plan.suggestions());

        return new OptimizeSqlResponse(job.getId(), plan.optimizedSql(), suggestions, warnings);
    }
}
