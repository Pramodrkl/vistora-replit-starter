package com.example.crawler.service;

import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;

@Service
public class CrawlerService {

    public Map<String, Object> crawlDatabase(String jdbcUrl, String username, String password) throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();

        // For SQLite we just provide jdbcUrl, username/password ignored
        try (Connection conn = DriverManager.getConnection(jdbcUrl)) {
            DatabaseMetaData meta = conn.getMetaData();

            try (ResultSet tablesRs = meta.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (tablesRs.next()) {
                    String tableName = tablesRs.getString("TABLE_NAME");
                    Map<String, Object> tableInfo = new LinkedHashMap<>();

                    // Columns
                    List<Map<String, Object>> columns = new ArrayList<>();
                    try (ResultSet colRs = meta.getColumns(null, null, tableName, null)) {
                        while (colRs.next()) {
                            Map<String, Object> col = new LinkedHashMap<>();
                            col.put("name", colRs.getString("COLUMN_NAME"));
                            col.put("type", colRs.getInt("DATA_TYPE"));
                            col.put("typeName", colRs.getString("TYPE_NAME"));
                            col.put("size", colRs.getInt("COLUMN_SIZE"));
                            col.put("nullable", colRs.getInt("NULLABLE") == DatabaseMetaData.columnNullable);
                            columns.add(col);
                        }
                    }
                    tableInfo.put("columns", columns);

                    // Primary Keys
                    List<String> primaryKeys = new ArrayList<>();
                    try (ResultSet pkRs = meta.getPrimaryKeys(null, null, tableName)) {
                        while (pkRs.next()) {
                            primaryKeys.add(pkRs.getString("COLUMN_NAME"));
                        }
                    }
                    tableInfo.put("primaryKeys", primaryKeys);

                    // Foreign Keys
                    List<Map<String, String>> foreignKeys = new ArrayList<>();
                    try (ResultSet fkRs = meta.getImportedKeys(null, null, tableName)) {
                        while (fkRs.next()) {
                            Map<String, String> fk = new LinkedHashMap<>();
                            fk.put("fkColumn", fkRs.getString("FKCOLUMN_NAME"));
                            fk.put("pkTable", fkRs.getString("PKTABLE_NAME"));
                            fk.put("pkColumn", fkRs.getString("PKCOLUMN_NAME"));
                            foreignKeys.add(fk);
                        }
                    }
                    tableInfo.put("foreignKeys", foreignKeys);

                    // Indexes
                    List<Map<String, Object>> indexes = new ArrayList<>();
                    try (ResultSet idxRs = meta.getIndexInfo(null, null, tableName, false, false)) {
                        while (idxRs.next()) {
                            Map<String, Object> idx = new LinkedHashMap<>();
                            idx.put("indexName", idxRs.getString("INDEX_NAME"));
                            idx.put("column", idxRs.getString("COLUMN_NAME"));
                            idx.put("nonUnique", idxRs.getBoolean("NON_UNIQUE"));
                            indexes.add(idx);
                        }
                    }
                    tableInfo.put("indexes", indexes);

                    result.put(tableName, tableInfo);
                }
            }
        }

        return result;
    }
}
