package com.example.crawler.generator;

import com.squareup.javapoet.*;
import javax.lang.model.element.Modifier;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class ModelGenerator {

    public static void generatePojo(String packageName, String className, List<Map<String, Object>> columns, Path outputDir) throws IOException {
        TypeSpec.Builder classBuilder = TypeSpec.classBuilder(className).addModifiers(Modifier.PUBLIC);

        for (Map<String, Object> col : columns) {
            String colName = ((String) col.get("name")).replaceAll("[^A-Za-z0-9_]","_");
            int sqlType = (int) col.get("type");
            String typeName = (String) col.get("typeName");
            int size = (int) col.get("size");
            String javaType = com.example.crawler.util.SqlTypeMapper.mapSqlTypeToJava(sqlType, typeName, size);

            TypeName fieldType = getTypeName(javaType);
            FieldSpec field = FieldSpec.builder(fieldType, colName, Modifier.PRIVATE).build();
            classBuilder.addField(field);

            MethodSpec getter = MethodSpec.methodBuilder("get" + capitalize(colName))
                    .addModifiers(Modifier.PUBLIC)
                    .returns(fieldType)
                    .addStatement("return this.$N", colName)
                    .build();
            classBuilder.addMethod(getter);

            MethodSpec setter = MethodSpec.methodBuilder("set" + capitalize(colName))
                    .addModifiers(Modifier.PUBLIC)
                    .addParameter(fieldType, colName)
                    .addStatement("this.$N = $N", colName, colName)
                    .build();
            classBuilder.addMethod(setter);
        }

        JavaFile javaFile = JavaFile.builder(packageName, classBuilder.build()).build();
        javaFile.writeTo(outputDir);
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static TypeName getTypeName(String javaType) {
        switch (javaType) {
            case "Integer": return ClassName.get(Integer.class);
            case "Long": return ClassName.get(Long.class);
            case "Float": return ClassName.get(Float.class);
            case "Double": return ClassName.get(Double.class);
            case "Boolean": return ClassName.get(Boolean.class);
            case "byte[]": return ArrayTypeName.of(TypeName.BYTE);
            case "java.sql.Date": return ClassName.get("java.sql","Date");
            case "java.sql.Timestamp": return ClassName.get("java.sql","Timestamp");
            case "java.sql.Time": return ClassName.get("java.sql","Time");
            default: return ClassName.get(String.class);
        }
    }
}
