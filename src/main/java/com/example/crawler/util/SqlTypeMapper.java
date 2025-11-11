package com.example.crawler.util;

import java.sql.Types;

public class SqlTypeMapper {
    public static String mapSqlTypeToJava(int sqlType, String typeName, int size) {
        switch (sqlType) {
            case Types.VARCHAR:
            case Types.CHAR:
            case Types.LONGVARCHAR:
            case Types.NVARCHAR:
            case Types.NCHAR:
            case Types.LONGNVARCHAR:
                return "String";
            case Types.INTEGER:
            case Types.SMALLINT:
            case Types.TINYINT:
                return "Integer";
            case Types.BIGINT:
                return "Long";
            case Types.FLOAT:
            case Types.REAL:
                return "Float";
            case Types.DOUBLE:
            case Types.NUMERIC:
            case Types.DECIMAL:
                return "Double";
            case Types.BIT:
            case Types.BOOLEAN:
                return "Boolean";
            case Types.DATE:
                return "java.sql.Date";
            case Types.TIMESTAMP:
            case Types.TIMESTAMP_WITH_TIMEZONE:
                return "java.sql.Timestamp";
            case Types.TIME:
                return "java.sql.Time";
            case Types.BLOB:
                return "byte[]";
            default:
                return "String";
        }
    }
}
