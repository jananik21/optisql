package com.optisql.rewrite;

/**
 * Single deterministic or future AI-driven rewrite applied to a parsed {@link Select} AST.
 * Implementations should mutate {@link RewriteContext#getRootSelect()} in place.
 */
public interface SqlRewriteStep {

    void apply(RewriteContext context);
}
