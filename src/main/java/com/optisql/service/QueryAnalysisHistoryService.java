package com.optisql.service;

import com.optisql.dto.QueryAnalysisResponse;
import com.optisql.dto.QueryHistoryEntry;
import com.optisql.entity.OptimizationJob;
import com.optisql.repository.OptimizationJobRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QueryAnalysisHistoryService {

    private static final int DEFAULT_HISTORY_LIMIT = 50;

    private final OptimizationJobRepository jobRepository;

    public QueryAnalysisHistoryService(OptimizationJobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Transactional
    public OptimizationJob save(QueryAnalysisResponse response) {
        OptimizationJob job = new OptimizationJob();
        job.setOriginalSql(response.getOriginalQuery());
        job.setOptimizedSql(response.getOptimizedQuery());
        job.setScore(response.getScore());
        job.setStatus(OptimizationJob.JobStatus.COMPLETED);
        return jobRepository.save(job);
    }

    @Transactional(readOnly = true)
    public List<QueryHistoryEntry> listRecent() {
        return jobRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, DEFAULT_HISTORY_LIMIT)).stream()
                .map(this::toEntry)
                .toList();
    }

    private QueryHistoryEntry toEntry(OptimizationJob job) {
        return new QueryHistoryEntry(
                job.getId(),
                job.getOriginalSql(),
                job.getOptimizedSql(),
                job.getScore(),
                job.getCreatedAt());
    }
}
