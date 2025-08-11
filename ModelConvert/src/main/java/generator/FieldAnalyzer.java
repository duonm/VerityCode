package generator;

import java.lang.reflect.Method;
import java.util.*;

/**
 * 字段分析工具 - 分析源模型和目标模型的字段映射关系
 */
public class FieldAnalyzer {
    
    /**
     * 分析字段映射关系
     */
    public static FieldMappingResult analyzeFields(Class<?> sourceClass, Class<?> targetClass) {
        Map<String, FieldInfo> sourceFields = extractFields(sourceClass);
        Map<String, FieldInfo> targetFields = extractFields(targetClass);
        
        List<AutoMapping> autoMappings = new ArrayList<>();
        List<SpecialMapping> specialMappings = new ArrayList<>();
        
        // 分析每个目标字段
        for (String targetFieldName : targetFields.keySet()) {
            FieldInfo targetField = targetFields.get(targetFieldName);
            FieldInfo sourceField = sourceFields.get(targetFieldName);
            
            if (sourceField != null) {
                // 源模型中存在同名字段
                if (isSameType(sourceField.getType(), targetField.getType())) {
                    // 相同类型，自动映射
                    autoMappings.add(new AutoMapping(targetFieldName, sourceField.getType(), targetField.getType()));
                } else {
                    // 不同类型，需要特殊处理
                    specialMappings.add(new SpecialMapping(targetFieldName, sourceField.getType(), targetField.getType(), "类型转换"));
                }
            } else {
                // 源模型中不存在同名字段，可能是计算字段或外部参数
                specialMappings.add(new SpecialMapping(targetFieldName, null, targetField.getType(), "计算字段或外部参数"));
            }
        }
        
        return new FieldMappingResult(autoMappings, specialMappings);
    }
    
    /**
     * 提取类的字段信息
     */
    private static Map<String, FieldInfo> extractFields(Class<?> clazz) {
        Map<String, FieldInfo> fields = new HashMap<>();
        Method[] methods = clazz.getMethods();
        
        // 提取getter方法
        Map<String, Method> getters = new HashMap<>();
        for (Method method : methods) {
            String methodName = method.getName();
            if ((methodName.startsWith("get") || methodName.startsWith("is")) 
                && method.getParameterCount() == 0 
                && !method.getReturnType().equals(void.class)
                && !methodName.equals("getClass")) {
                
                String fieldName = extractFieldName(methodName);
                getters.put(fieldName, method);
            }
        }
        
        // 提取setter方法
        Map<String, Method> setters = new HashMap<>();
        for (Method method : methods) {
            String methodName = method.getName();
            if (methodName.startsWith("set") 
                && method.getParameterCount() == 1 
                && method.getReturnType().equals(void.class)) {
                
                String fieldName = extractFieldName(methodName);
                setters.put(fieldName, method);
            }
        }
        
        // 匹配getter和setter
        for (String fieldName : getters.keySet()) {
            if (setters.containsKey(fieldName)) {
                Method getter = getters.get(fieldName);
                Method setter = setters.get(fieldName);
                Class<?> type = getter.getReturnType();
                fields.put(fieldName, new FieldInfo(fieldName, type, getter, setter));
            }
        }
        
        return fields;
    }
    
    /**
     * 从方法名提取字段名
     */
    private static String extractFieldName(String methodName) {
        String fieldName;
        if (methodName.startsWith("is")) {
            fieldName = methodName.substring(2);
        } else {
            fieldName = methodName.substring(3);
        }
        return Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
    }
    
    /**
     * 判断是否为相同类型
     */
    private static boolean isSameType(Class<?> sourceType, Class<?> targetType) {
        return sourceType.equals(targetType);
    }
    
    /**
     * 字段信息
     */
    public static class FieldInfo {
        private final String name;
        private final Class<?> type;
        private final Method getter;
        private final Method setter;
        
        public FieldInfo(String name, Class<?> type, Method getter, Method setter) {
            this.name = name;
            this.type = type;
            this.getter = getter;
            this.setter = setter;
        }
        
        public String getName() { return name; }
        public Class<?> getType() { return type; }
        public Method getGetter() { return getter; }
        public Method getSetter() { return setter; }
    }
    
    /**
     * 自动映射信息
     */
    public static class AutoMapping {
        private final String fieldName;
        private final Class<?> sourceType;
        private final Class<?> targetType;
        
        public AutoMapping(String fieldName, Class<?> sourceType, Class<?> targetType) {
            this.fieldName = fieldName;
            this.sourceType = sourceType;
            this.targetType = targetType;
        }
        
        public String getFieldName() { return fieldName; }
        public Class<?> getSourceType() { return sourceType; }
        public Class<?> getTargetType() { return targetType; }
    }
    
    /**
     * 特殊映射信息
     */
    public static class SpecialMapping {
        private final String fieldName;
        private final Class<?> sourceType;
        private final Class<?> targetType;
        private final String reason;
        
        public SpecialMapping(String fieldName, Class<?> sourceType, Class<?> targetType, String reason) {
            this.fieldName = fieldName;
            this.sourceType = sourceType;
            this.targetType = targetType;
            this.reason = reason;
        }
        
        public String getFieldName() { return fieldName; }
        public Class<?> getSourceType() { return sourceType; }
        public Class<?> getTargetType() { return targetType; }
        public String getReason() { return reason; }
    }
    
    /**
     * 字段映射分析结果
     */
    public static class FieldMappingResult {
        private final List<AutoMapping> autoMappings;
        private final List<SpecialMapping> specialMappings;
        
        public FieldMappingResult(List<AutoMapping> autoMappings, List<SpecialMapping> specialMappings) {
            this.autoMappings = autoMappings;
            this.specialMappings = specialMappings;
        }
        
        public List<AutoMapping> getAutoMappings() { return autoMappings; }
        public List<SpecialMapping> getSpecialMappings() { return specialMappings; }
    }
}