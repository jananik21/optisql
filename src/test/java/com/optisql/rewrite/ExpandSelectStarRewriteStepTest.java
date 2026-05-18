package com.optisql.rewrite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.optisql.metadata.TableColumnMetadataService;
import com.optisql.parser.JsqlParserParsedQueryParsingService;
import com.optisql.validator.DefaultQuerySafetyValidator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExpandSelectStarRewriteStepTest {

    @Mock
    private TableColumnMetadataService columnMetadataService;

    private QueryRewriteService queryRewriteService;

    @BeforeEach
    void setUp() {
        JsqlParserParsedQueryParsingService parsingService =
                new JsqlParserParsedQueryParsingService(new DefaultQuerySafetyValidator());
        queryRewriteService = new QueryRewriteService(
                parsingService, List.of(new ExpandSelectStarRewriteStep(columnMetadataService)));
    }

    @Test
    void expandsSelectStarWithRealColumns() throws Exception {
        when(columnMetadataService.getColumnNames(eq("mfi_actor"), eq("employee")))
                .thenReturn(List.of("id", "formatted_id", "first_name"));

        String result = queryRewriteService.rewrite(
                "SELECT * FROM mfi_actor.employee WHERE formatted_id = 'RM001'");

        assertThat(result).contains("id");
        assertThat(result).contains("formatted_id");
        assertThat(result).contains("first_name");
        assertThat(result).doesNotContain("__optisql_explicit_columns__");
        assertThat(result).doesNotContain("*");
        assertThat(result).contains("mfi_actor.employee");
        assertThat(result).contains("formatted_id = 'RM001'");
    }

    @Test
    void leavesQueryUnchangedWhenMetadataMissing() throws Exception {
        when(columnMetadataService.getColumnNames(eq("mfi_actor"), eq("employee")))
                .thenReturn(List.of());

        String result = queryRewriteService.rewrite("SELECT * FROM mfi_actor.employee");

        assertThat(result).contains("*");
        assertThat(result).doesNotContain("__optisql_explicit_columns__");
    }
}
