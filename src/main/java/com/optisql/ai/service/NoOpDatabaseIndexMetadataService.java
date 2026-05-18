package com.optisql.ai.service;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NoOpDatabaseIndexMetadataService implements DatabaseIndexMetadataService {

    @Override
    public List<String> fetchIndexesForTables(List<String> tableNames) {
        return List.of();
    }
}
