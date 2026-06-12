package com.kisansathi.wrapper.common;

import com.kisansathi.enums.FilterOperator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FieldFilter {

    private String field;
    private FilterOperator operator;
    private String value;
}
