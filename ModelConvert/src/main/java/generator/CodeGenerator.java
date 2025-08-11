package generator;

import generator.FieldAnalyzer.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * 代码生成器 - 生成高性能的转换器代码
 */
public class CodeGenerator {
    
    /**
     * 生成转换器代码
     */
    public static String generateConverter(Class<?> sourceClass, Class<?> targetClass) {
        // 分析字段映射关系
        FieldMappingResult mappingResult = FieldAnalyzer.analyzeFields(sourceClass, targetClass);
        
        // 生成代码
        StringBuilder code = new StringBuilder();
        
        // 包声明
        code.append("package ").append(sourceClass.getPackage().getName()).append(";\n\n");
        
        // 导入语句
        generateImports(code, targetClass);
        
        // 类声明和字段
        generateClassDeclaration(code, sourceClass, targetClass);
        
        // 转换方法
        generateConvertMethods(code, targetClass, mappingResult);
        
        // 类结束（Lombok自动生成getter/setter/toString等方法）
        code.append("}\n");
        
        return code.toString();
    }
    
    /**
     * 保存代码到文件
     */
    public static void saveToFile(String code, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(code);
            System.out.println("代码已生成到: " + filePath);
        } catch (IOException e) {
            throw new RuntimeException("保存文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 生成导入语句
     */
    private static void generateImports(StringBuilder code, Class<?> targetClass) {
        code.append("import core.BaseConverter;\n");
        code.append("import java.util.*;\n");
        code.append("import lombok.Data;\n");
        code.append("import lombok.Builder;\n");
        code.append("import lombok.NoArgsConstructor;\n");
        code.append("import lombok.AllArgsConstructor;\n");
        code.append("import org.apache.commons.lang3.StringUtils;\n");
        code.append("import org.apache.commons.collections4.CollectionUtils;\n\n");
    }
    
    /**
     * 生成类声明和字段
     */
    private static void generateClassDeclaration(StringBuilder code, Class<?> sourceClass, Class<?> targetClass) {
        String sourceClassName = sourceClass.getSimpleName();
        String targetClassName = targetClass.getSimpleName();
        
        code.append("/**\n");
        code.append(" * ").append(sourceClassName).append("转换器 - 自动生成\n");
        code.append(" * 源模型: ").append(sourceClassName).append("\n");
        code.append(" * 目标模型: ").append(targetClassName).append("\n");
        code.append(" * 生成时间: ").append(new java.util.Date()).append("\n");
        code.append(" */\n");
        code.append("public class ").append(sourceClassName).append(" extends BaseConverter<").append(targetClassName).append("> {\n\n");
        
        // 生成字段声明（从源类分析得出）
        generateFieldDeclarations(code, sourceClass);
    }
    
    /**
     * 生成字段声明
     */
    private static void generateFieldDeclarations(StringBuilder code, Class<?> sourceClass) {
        code.append("    // ========== 字段声明 ==========\n");
        
        try {
            java.lang.reflect.Field[] fields = sourceClass.getDeclaredFields();
            for (java.lang.reflect.Field field : fields) {
                // 跳过静态字段和常量
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) || 
                    java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                    continue;
                }
                
                String fieldType = getSimpleTypeName(field.getType());
                code.append("    private ").append(fieldType).append(" ").append(field.getName()).append(";\n");
            }
        } catch (Exception e) {
            code.append("    // 注意: 请手动添加字段声明\n");
        }
        
        code.append("\n");
    }
    
    /**
     * 生成转换方法
     */
    private static void generateConvertMethods(StringBuilder code, Class<?> targetClass, FieldMappingResult mappingResult) {
        String targetClassName = targetClass.getSimpleName();
        
        // convert() 方法
        code.append("    /**\n");
        code.append("     * 转换为目标对象\n");
        code.append("     */\n");
        code.append("    @Override\n");
        code.append("    public ").append(targetClassName).append(" convert() {\n");
        code.append("        return convert(Collections.emptyMap());\n");
        code.append("    }\n\n");
        
        // convert(Map<String, Object> params) 方法
        code.append("    /**\n");
        code.append("     * 转换为目标对象，支持外部参数\n");
        code.append("     */\n");
        code.append("    @Override\n");
        code.append("    public ").append(targetClassName).append(" convert(Map<String, Object> params) {\n");
        code.append("        ").append(targetClassName).append(" target = new ").append(targetClassName).append("();\n\n");
        
        // 自动映射的字段
        List<AutoMapping> autoMappings = mappingResult.getAutoMappings();
        if (!autoMappings.isEmpty()) {
            code.append("        // ========== 自动映射字段（相同类型） ==========\n");
            for (AutoMapping mapping : autoMappings) {
                String fieldName = mapping.getFieldName();
                String capitalizedFieldName = capitalize(fieldName);
                code.append("        target.set").append(capitalizedFieldName).append("(this.").append(fieldName).append(");")
                    .append("  // ").append(getSimpleTypeName(mapping.getSourceType())).append(" -> ")
                    .append(getSimpleTypeName(mapping.getTargetType())).append("\n");
            }
            code.append("\n");
        }
        
        // 特殊映射的字段
        List<SpecialMapping> specialMappings = mappingResult.getSpecialMappings();
        if (!specialMappings.isEmpty()) {
            code.append("        // ========== 特殊字段映射（需要手动实现） ==========\n");
            for (SpecialMapping mapping : specialMappings) {
                String fieldName = mapping.getFieldName();
                String capitalizedFieldName = capitalize(fieldName);
                String sourceTypeName = mapping.getSourceType() != null ? getSimpleTypeName(mapping.getSourceType()) : "无";
                String targetTypeName = getSimpleTypeName(mapping.getTargetType());
                
                code.append("        // TODO: target.set").append(capitalizedFieldName).append("(?);")
                    .append("  // ").append(sourceTypeName).append(" -> ").append(targetTypeName)
                    .append(" (").append(mapping.getReason()).append(")\n");
            }
            code.append("\n");
        }
        
        code.append("        return target;\n");
        code.append("    }\n\n");
    }
    
    
    /**
     * 首字母大写
     */
    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
    
    /**
     * 获取简单类型名
     */
    private static String getSimpleTypeName(Class<?> type) {
        if (type.isArray()) {
            return getSimpleTypeName(type.getComponentType()) + "[]";
        }
        
        String name = type.getSimpleName();
        if (name.isEmpty()) {
            // 处理泛型类型
            name = type.getName();
            int lastDot = name.lastIndexOf('.');
            if (lastDot >= 0) {
                name = name.substring(lastDot + 1);
            }
        }
        
        // 处理常见的泛型类型
        if (name.startsWith("List") || name.startsWith("ArrayList")) {
            return "List<String>"; // 简化处理，实际项目中可以更精确
        }
        if (name.startsWith("Map") || name.startsWith("HashMap")) {
            return "Map<String, Object>";
        }
        
        return name;
    }
}