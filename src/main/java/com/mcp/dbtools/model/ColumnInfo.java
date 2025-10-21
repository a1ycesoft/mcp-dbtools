package com.mcp.dbtools.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 列信息模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColumnInfo {
    private String columnName;
    private String columnType;
    private String dataType;
    private String columnComment;
    private String isNullable;
    private String columnKey;
    private String columnDefault;
    private String extra;
    private Long characterMaximumLength;
    private Long numericPrecision;
    private Long numericScale;
}
