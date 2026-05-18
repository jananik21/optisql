package com.optisql.rewrite;

import java.util.ArrayList;
import java.util.List;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.FromItem;
import net.sf.jsqlparser.statement.select.Join;
import net.sf.jsqlparser.statement.select.PlainSelect;
import org.springframework.util.StringUtils;

final class FromClauseTableResolver {

    record ResolvedTable(String schema, String tableName, net.sf.jsqlparser.expression.Alias alias) {

        Table toColumnTable() {
            Table t = new Table();
            if (alias != null && StringUtils.hasText(alias.getName())) {
                t.setName(alias.getName());
            } else if (StringUtils.hasText(schema)) {
                t.setSchemaName(schema);
                t.setName(tableName);
            } else {
                t.setName(tableName);
            }
            return t;
        }
    }

    private FromClauseTableResolver() {}

    static List<ResolvedTable> resolve(PlainSelect plain) {
        List<ResolvedTable> tables = new ArrayList<>();
        FromItem from = plain.getFromItem();
        if (from != null) {
            collect(from, tables);
        }
        List<Join> joins = plain.getJoins();
        if (joins != null) {
            for (Join join : joins) {
                if (join.getRightItem() != null) {
                    collect(join.getRightItem(), tables);
                }
            }
        }
        return tables;
    }

    private static void collect(FromItem item, List<ResolvedTable> out) {
        if (item instanceof Table table) {
            out.add(new ResolvedTable(table.getSchemaName(), table.getName(), table.getAlias()));
        }
    }
}
