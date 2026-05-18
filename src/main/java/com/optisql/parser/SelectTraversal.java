package com.optisql.parser;

import java.util.function.Consumer;
import net.sf.jsqlparser.statement.select.ParenthesedSelect;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SetOperationList;

public final class SelectTraversal {

    private SelectTraversal() {}

    public static void visitPlainSelects(Select select, Consumer<PlainSelect> consumer) {
        PlainSelect plain = select.getPlainSelect();
        if (plain != null) {
            consumer.accept(plain);
            return;
        }
        if (select instanceof SetOperationList sol) {
            for (Select inner : sol.getSelects()) {
                visitPlainSelects(inner, consumer);
            }
            return;
        }
        if (select instanceof ParenthesedSelect ps) {
            Select inner = ps.getSelect();
            if (inner != null) {
                visitPlainSelects(inner, consumer);
            }
        }
    }
}
