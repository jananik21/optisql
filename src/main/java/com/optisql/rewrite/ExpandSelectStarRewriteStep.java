package com.optisql.rewrite;

import com.optisql.metadata.TableColumnMetadataService;
import com.optisql.parser.SelectTraversal;
import java.util.ArrayList;
import java.util.List;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.AllColumns;
import net.sf.jsqlparser.statement.select.AllTableColumns;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.SelectItem;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Replaces {@code SELECT *} with explicit column names loaded from the explain database
 * ({@code information_schema.columns}), matching schemas such as {@code mfi_actor.employee}.
 */
@Component
@Order(10)
@ConditionalOnBean(TableColumnMetadataService.class)
public class ExpandSelectStarRewriteStep implements SqlRewriteStep {

    private final TableColumnMetadataService columnMetadataService;

    public ExpandSelectStarRewriteStep(TableColumnMetadataService columnMetadataService) {
        this.columnMetadataService = columnMetadataService;
    }

    @Override
    public void apply(RewriteContext context) {
        SelectTraversal.visitPlainSelects(context.getRootSelect(), this::rewritePlainSelect);
    }

    private void rewritePlainSelect(PlainSelect plain) {
        List<SelectItem<?>> items = plain.getSelectItems();
        if (items == null || items.isEmpty()) {
            return;
        }
        List<SelectItem<?>> expanded = new ArrayList<>();
        boolean changed = false;
        for (SelectItem<?> item : items) {
            List<SelectItem<?>> replacement = expandStarItem(plain, item);
            if (replacement != null) {
                expanded.addAll(replacement);
                changed = true;
            } else {
                expanded.add(item);
            }
        }
        if (changed) {
            plain.setSelectItems(expanded);
        }
    }

  private List<SelectItem<?>> expandStarItem(PlainSelect plain, SelectItem<?> item) {
        var expression = item.getExpression();
        if (expression instanceof AllTableColumns atc) {
            return expandTableColumns(atc.getTable());
        }
        if (expression instanceof AllColumns) {
            return expandAllFromTables(plain);
        }
        return null;
    }

    private List<SelectItem<?>> expandTableColumns(Table table) {
        if (table == null || table.getName() == null) {
            return null;
        }
        List<String> columns = columnMetadataService.getColumnNames(table.getSchemaName(), table.getName());
        if (columns.isEmpty()) {
            return null;
        }
        Table columnTable = table.getAlias() != null ? aliasOnlyTable(table) : table;
        List<SelectItem<?>> items = new ArrayList<>();
        for (String col : columns) {
            items.add(SelectItem.from(new Column(columnTable, col)));
        }
        return items;
    }

    private List<SelectItem<?>> expandAllFromTables(PlainSelect plain) {
        List<FromClauseTableResolver.ResolvedTable> tables = FromClauseTableResolver.resolve(plain);
        if (tables.isEmpty()) {
            return null;
        }
        List<SelectItem<?>> items = new ArrayList<>();
        for (FromClauseTableResolver.ResolvedTable table : tables) {
            List<String> columns =
                    columnMetadataService.getColumnNames(table.schema(), table.tableName());
            if (columns.isEmpty()) {
                return null;
            }
            Table columnTable = table.toColumnTable();
            for (String col : columns) {
                items.add(SelectItem.from(new Column(columnTable, col)));
            }
        }
        return items;
    }

    private static Table aliasOnlyTable(Table table) {
        Table t = new Table();
        if (table.getAlias() != null) {
            t.setAlias(table.getAlias());
            t.setName(table.getAlias().getName());
        }
        return t;
    }
}
