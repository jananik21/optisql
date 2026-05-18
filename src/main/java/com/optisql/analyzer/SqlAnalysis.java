package com.optisql.analyzer;

import java.util.List;

public record SqlAnalysis(List<String> warnings, List<String> hints) {
}
