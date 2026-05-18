package com.optisql.controller;

import com.optisql.dto.QueryAnalysisRequest;
import com.optisql.dto.QueryAnalysisResponse;
import com.optisql.dto.QueryHistoryEntry;
import com.optisql.service.QueryAnalysisService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/query", produces = MediaType.APPLICATION_JSON_VALUE)
public class SqlQueryAnalysisController {

    private final QueryAnalysisService queryAnalysisService;

    public SqlQueryAnalysisController(QueryAnalysisService queryAnalysisService) {
        this.queryAnalysisService = queryAnalysisService;
    }

    @PostMapping(path = "/analyze", consumes = MediaType.APPLICATION_JSON_VALUE)
    public QueryAnalysisResponse analyze(@Valid @RequestBody QueryAnalysisRequest request) {
        return queryAnalysisService.analyzeQuery(request.getQuery());
    }

    @GetMapping(path = "/history")
    public List<QueryHistoryEntry> history() {
        return queryAnalysisService.listHistory();
    }
}
