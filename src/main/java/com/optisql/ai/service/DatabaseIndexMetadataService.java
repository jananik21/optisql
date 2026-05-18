package com.optisql.ai.service;

import java.util.List;

/**
 * Fetches existing index definitions for tables referenced in a query.
 */
public interface DatabaseIndexMetadataService {

    List<String> fetchIndexesForTables(List<String> tableNames);
}
