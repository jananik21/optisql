package com.optisql.service;

import com.optisql.dto.QueryAnalysisResponse;
import com.optisql.dto.QueryHistoryEntry;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QueryAnalysisService {

    private final QueryAnalysisOrchestrator orchestrator;
    private final QueryAnalysisHistoryService historyService;

    public QueryAnalysisService(
            QueryAnalysisOrchestrator orchestrator, QueryAnalysisHistoryService historyService) {
        this.orchestrator = orchestrator;
        this.historyService = historyService;
    }

    @Transactional
    public QueryAnalysisResponse analyzeQuery(String query) {
        QueryAnalysisResponse response = orchestrator.analyze(query);
        historyService.save(response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<QueryHistoryEntry> listHistory() {
        return historyService.listRecent();
    }
}
