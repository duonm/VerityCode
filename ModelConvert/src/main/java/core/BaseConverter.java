package core;

/**
 * 转换器基类
 * 提供通用的转换接口
 */
public abstract class BaseConverter<S, T> {
    
    /**
     * 转换方法
     * @param source 源对象
     * @return 目标对象
     */
    public abstract T convert(S source);
    
    /**
     * 批量转换
     * @param sources 源对象列表
     * @return 目标对象列表
     */
    public java.util.List<T> convertList(java.util.List<S> sources) {
        if (sources == null || sources.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        java.util.List<T> results = new java.util.ArrayList<>();
        for (S source : sources) {
            T target = convert(source);
            if (target != null) {
                results.add(target);
            }
        }
        return results;
    }
}