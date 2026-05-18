package com.optisql.rewrite;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.sf.jsqlparser.statement.select.Select;

@Getter
@RequiredArgsConstructor
public final class RewriteContext {

    private final String originalSql;
    private final Select rootSelect;
}
