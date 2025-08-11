package core;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 运行时字段缓存转换器
 * 第一次转换时分析字段并缓存，后续转换直接使用缓存
 */
public class CachedFieldConverter<S, T> {
    
    // 全局缓存，避免重复分析相同的类组合
    private static final Map<String, FieldMappingCache> GLOBAL_CACHE = new ConcurrentHashMap<>();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    
    private final Class<S> sourceClass;
    private final Class<T> targetClass;
    private volatile FieldMappingCache mappingCache;
    
    public CachedFieldConverter(Class<S> sourceClass, Class<T> targetClass) {
        this.sourceClass = sourceClass;
        this.targetClass = targetClass;
    }
    
    /**
     * 高性能转换方法
     */
    public T convert(S source) {
        if (source == null) {
            return null;
        }
        
        // 懒加载缓存，只在第一次调用时初始化
        if (mappingCache == null) {
            synchronized (this) {
                if (mappingCache == null) {
                    mappingCache = getOrCreateCache();
                }
            }
        }
        
        return mappingCache.convert(source);
    }
    
    /**
     * 获取或创建字段映射缓存
     */
    private FieldMappingCache getOrCreateCache() {
        String cacheKey = sourceClass.getName() + "->" + targetClass.getName();
        return GLOBAL_CACHE.computeIfAbsent(cacheKey, k -> analyzeAndCreateCache());
    }
    
    /**
     * 分析字段并创建缓存
     */
    private FieldMappingCache analyzeAndCreateCache() {
        Map<String, Field> sourceFields = getFieldMap(sourceClass);
        Map<String, Field> targetFields = getFieldMap(targetClass);
        
        List<DirectFieldMapping> directMappings = new ArrayList<>();
        List<ConvertFieldMapping> convertMappings = new ArrayList<>();
        List<ComplexFieldMapping> complexMappings = new ArrayList<>();
        
        // 分析字段映射关系
        for (Map.Entry<String, Field> entry : sourceFields.entrySet()) {
            String fieldName = entry.getKey();
            Field sourceField = entry.getValue();
            Field targetField = targetFields.get(fieldName);
            
            if (targetField == null) {
                continue; // 目标类没有对应字段，跳过
            }
            
            // 设置字段可访问
            sourceField.setAccessible(true);
            targetField.setAccessible(true);
            
            // 根据类型关系分类处理
            if (isSameType(sourceField, targetField)) {
                // 相同类型直接映射
                directMappings.add(new DirectFieldMapping(sourceField, targetField));
            } else if (isSimpleConversion(sourceField, targetField)) {
                // 简单类型转换
                convertMappings.add(new ConvertFieldMapping(sourceField, targetField));
            } else {
                // 复杂类型转换
                complexMappings.add(new ComplexFieldMapping(sourceField, targetField));
            }
        }
        
        return new FieldMappingCache(targetClass, directMappings, convertMappings, complexMappings);
    }
    
    /**
     * 获取类的所有字段映射
     */
    private Map<String, Field> getFieldMap(Class<?> clazz) {
        Map<String, Field> fieldMap = new HashMap<>();
        Field[] fields = clazz.getDeclaredFields();
        
        for (Field field : fields) {
            fieldMap.put(field.getName(), field);
        }
        
        return fieldMap;
    }
    
    /**
     * 判断是否为相同类型
     */
    private boolean isSameType(Field sourceField, Field targetField) {
        return sourceField.getType().equals(targetField.getType());
    }
    
    /**
     * 判断是否为简单类型转换
     */
    private boolean isSimpleConversion(Field sourceField, Field targetField) {
        Class<?> sourceType = sourceField.getType();
        Class<?> targetType = targetField.getType();
        
        // 基本类型到String的转换
        return targetType == String.class && 
               (sourceType.isPrimitive() || Number.class.isAssignableFrom(sourceType));
    }
    
    /**
     * 字段映射缓存类
     */
    private static class FieldMappingCache {
        private final Class<?> targetClass;
        private final List<DirectFieldMapping> directMappings;
        private final List<ConvertFieldMapping> convertMappings;
        private final List<ComplexFieldMapping> complexMappings;
        
        public FieldMappingCache(Class<?> targetClass,
                               List<DirectFieldMapping> directMappings,
                               List<ConvertFieldMapping> convertMappings,
                               List<ComplexFieldMapping> complexMappings) {
            this.targetClass = targetClass;
            this.directMappings = directMappings;
            this.convertMappings = convertMappings;
            this.complexMappings = complexMappings;
        }
        
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source) {
            try {
                T target = (T) targetClass.getDeclaredConstructor().newInstance();
                
                // 批量处理直接映射字段
                for (DirectFieldMapping mapping : directMappings) {
                    mapping.copy(source, target);
                }
                
                // 批量处理类型转换字段
                for (ConvertFieldMapping mapping : convertMappings) {
                    mapping.convertAndCopy(source, target);
                }
                
                // 批量处理复杂转换字段
                for (ComplexFieldMapping mapping : complexMappings) {
                    mapping.complexConvertAndCopy(source, target);
                }
                
                return target;
            } catch (Exception e) {
                throw new RuntimeException("转换失败: " + e.getMessage(), e);
            }
        }
    }
    
    /**
     * 直接字段映射（相同类型）
     */
    private static class DirectFieldMapping {
        private final Field sourceField;
        private final Field targetField;
        
        public DirectFieldMapping(Field sourceField, Field targetField) {
            this.sourceField = sourceField;
            this.targetField = targetField;
        }
        
        public void copy(Object source, Object target) {
            try {
                Object value = sourceField.get(source);
                targetField.set(target, value);
            } catch (Exception e) {
                throw new RuntimeException("直接映射失败: " + sourceField.getName(), e);
            }
        }
    }
    
    /**
     * 类型转换字段映射
     */
    private static class ConvertFieldMapping {
        private final Field sourceField;
        private final Field targetField;
        
        public ConvertFieldMapping(Field sourceField, Field targetField) {
            this.sourceField = sourceField;
            this.targetField = targetField;
        }
        
        public void convertAndCopy(Object source, Object target) {
            try {
                Object value = sourceField.get(source);
                if (value != null) {
                    String convertedValue = String.valueOf(value);
                    targetField.set(target, convertedValue);
                }
            } catch (Exception e) {
                throw new RuntimeException("类型转换失败: " + sourceField.getName(), e);
            }
        }
    }
    
    /**
     * 复杂类型转换字段映射
     */
    private static class ComplexFieldMapping {
        private final Field sourceField;
        private final Field targetField;
        
        public ComplexFieldMapping(Field sourceField, Field targetField) {
            this.sourceField = sourceField;
            this.targetField = targetField;
        }
        
        public void complexConvertAndCopy(Object source, Object target) {
            try {
                Object value = sourceField.get(source);
                if (value != null) {
                    String jsonValue = OBJECT_MAPPER.writeValueAsString(value);
                    targetField.set(target, jsonValue);
                }
            } catch (Exception e) {
                throw new RuntimeException("复杂转换失败: " + sourceField.getName(), e);
            }
        }
    }
}