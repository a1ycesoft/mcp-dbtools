package com.mcp.dbtools.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 表信息模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableInfo {
    private String tableName;
    private String tableComment;
    private String engine;
    private String tableCollation;
    private Long tableRows;
    private Long dataLength;
    private String createTime;
    private List<ColumnInfo> columns;
}
