package com.optisql.optimizer.rules;

import com.optisql.dto.ParsedQuery;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.sf.jsqlparser.statement.select.Select;

@Getter
@RequiredArgsConstructor
public final class OptimizationRuleContext {

    private final String sql;
    private final ParsedQuery parsedQuery;
    private final Select rootSelect;
}
