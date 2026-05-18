package com.optisql.rewrite;

import com.optisql.parser.SelectTraversal;
import java.util.concurrent.atomic.AtomicBoolean;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.statement.select.Limit;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Adds {@code LIMIT 100} on the root {@link Select} when neither {@code LIMIT} nor {@code TOP} is
 * present. Subqueries are left unchanged to preserve semantics.
 */
@Component
@Order(20)
public class AddDefaultLimitRewriteStep implements SqlRewriteStep {

    public static final int DEFAULT_LIMIT = 100;

    @Override
    public void apply(RewriteContext context) {
        Select root = context.getRootSelect();
        if (root.getLimit() != null) {
            return;
        }
        AtomicBoolean topFound = new AtomicBoolean(false);
        SelectTraversal.visitPlainSelects(root, plain -> {
            if (plain.getTop() != null) {
                topFound.set(true);
            }
        });
        if (topFound.get()) {
            return;
        }
        Limit limit = new Limit();
        limit.setRowCount(new LongValue(DEFAULT_LIMIT));
        root.setLimit(limit);
    }
}
