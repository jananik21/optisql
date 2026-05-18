package com.optisql.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParsedQuery {

    private List<String> tableNames;
    private List<String> selectedColumns;
    private List<String> whereColumns;
    private List<ParsedJoin> joins;
}
