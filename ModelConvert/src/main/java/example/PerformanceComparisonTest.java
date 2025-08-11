package example;

import core.CachedFieldConverter;
import java.util.*;

/**
 * 性能对比测试类
 * 对比运行时缓存方案 vs 直接getter/setter调用 vs 直接字段访问
 * 测试数据量：100万条
 */
public class PerformanceComparisonTest {
    
    private static final int TEST_SIZE = 1_000_000; // 100万条数据
    
    public static void main(String[] args) {
        System.out.println("=== 高性能转换方案对比测试 ===");
        System.out.println("测试数据量: " + TEST_SIZE + " 条");
        System.out.println();
        
        // 准备测试数据
        List<UserModel> testData = prepareTestData();
        System.out.println("测试数据准备完成");
        System.out.println();
        
        // 预热JVM
        warmupJVM(testData);
        System.out.println("JVM预热完成");
        System.out.println();
        
        // 方案1：运行时缓存方案
        testCachedFieldConverter(testData);
        
        // 方案2：直接getter/setter调用
        testDirectGetterSetter(testData);
        
        // 方案3：直接字段访问
        testDirectFieldAccess(testData);
        
        // 内存使用对比
        compareMemoryUsage();
        
        System.out.println("=== 测试完成 ===");
    }
    
    /**
     * 准备测试数据
     */
    private static List<UserModel> prepareTestData() {
        List<UserModel> data = new ArrayList<>(TEST_SIZE);
        
        for (int i = 0; i < TEST_SIZE; i++) {
            UserModel user = new UserModel();
            user.setId(1000000 + i);
            user.setName("用户" + i);
            user.setAge(20 + (i % 50));
            user.setHobbies(Arrays.asList("爱好" + (i % 10) + "A", "爱好" + (i % 10) + "B"));
            user.setEmail("user" + i + "@example.com");
            data.add(user);
        }
        
        return data;
    }
    
    /**
     * JVM预热
     */
    private static void warmupJVM(List<UserModel> testData) {
        CachedFieldConverter<UserModel, UserDTO> converter = new CachedFieldConverter<>(UserModel.class, UserDTO.class);
        
        // 预热各种方案
        for (int i = 0; i < 1000; i++) {
            UserModel user = testData.get(i % 100);
            
            // 预热缓存转换器
            converter.convert(user);
            
            // 预热直接调用
            convertDirectGetterSetter(user);
            
            // 预热直接字段访问
            convertDirectFieldAccess(user);
        }
    }
    
    /**
     * 测试方案1：运行时缓存转换器
     */
    private static void testCachedFieldConverter(List<UserModel> testData) {
        System.out.println("=== 方案1：运行时缓存转换器 ===");
        
        CachedFieldConverter<UserModel, UserDTO> converter = new CachedFieldConverter<>(UserModel.class, UserDTO.class);
        
        // 记录内存使用
        long memoryBefore = getUsedMemory();
        
        // 性能测试
        long startTime = System.currentTimeMillis();
        List<UserDTO> results = new ArrayList<>(TEST_SIZE);
        
        for (UserModel user : testData) {
            results.add(converter.convert(user));
        }
        
        long endTime = System.currentTimeMillis();
        long memoryAfter = getUsedMemory();
        
        // 输出结果
        long duration = endTime - startTime;
        long memoryUsed = memoryAfter - memoryBefore;
        
        System.out.println("转换耗时: " + duration + "ms");
        System.out.println("转换速度: " + (TEST_SIZE * 1000L / duration) + " 条/秒");
        System.out.println("内存增量: " + (memoryUsed / 1024 / 1024) + "MB");
        System.out.println("结果数量: " + results.size());
        System.out.println("第一条结果: " + results.get(0).getName() + " -> " + results.get(0).getId());
        System.out.println();
    }
    
    /**
     * 测试方案2：直接getter/setter调用
     */
    private static void testDirectGetterSetter(List<UserModel> testData) {
        System.out.println("=== 方案2：直接getter/setter调用 ===");
        
        // 记录内存使用
        long memoryBefore = getUsedMemory();
        
        // 性能测试
        long startTime = System.currentTimeMillis();
        List<UserDTO> results = new ArrayList<>(TEST_SIZE);
        
        for (UserModel user : testData) {
            results.add(convertDirectGetterSetter(user));
        }
        
        long endTime = System.currentTimeMillis();
        long memoryAfter = getUsedMemory();
        
        // 输出结果
        long duration = endTime - startTime;
        long memoryUsed = memoryAfter - memoryBefore;
        
        System.out.println("转换耗时: " + duration + "ms");
        System.out.println("转换速度: " + (TEST_SIZE * 1000L / duration) + " 条/秒");
        System.out.println("内存增量: " + (memoryUsed / 1024 / 1024) + "MB");
        System.out.println("结果数量: " + results.size());
        System.out.println("第一条结果: " + results.get(0).getName() + " -> " + results.get(0).getId());
        System.out.println();
    }
    
    /**
     * 测试方案3：直接字段访问
     */
    private static void testDirectFieldAccess(List<UserModel> testData) {
        System.out.println("=== 方案3：直接字段访问 ===");
        
        // 记录内存使用
        long memoryBefore = getUsedMemory();
        
        // 性能测试
        long startTime = System.currentTimeMillis();
        List<UserDTO> results = new ArrayList<>(TEST_SIZE);
        
        for (UserModel user : testData) {
            results.add(convertDirectFieldAccess(user));
        }
        
        long endTime = System.currentTimeMillis();
        long memoryAfter = getUsedMemory();
        
        // 输出结果
        long duration = endTime - startTime;
        long memoryUsed = memoryAfter - memoryBefore;
        
        System.out.println("转换耗时: " + duration + "ms");
        System.out.println("转换速度: " + (TEST_SIZE * 1000L / duration) + " 条/秒");
        System.out.println("内存增量: " + (memoryUsed / 1024 / 1024) + "MB");
        System.out.println("结果数量: " + results.size());
        System.out.println("第一条结果: " + results.get(0).getName() + " -> " + results.get(0).getId());
        System.out.println();
    }
    
    /**
     * 直接getter/setter转换实现
     */
    private static UserDTO convertDirectGetterSetter(UserModel source) {
        if (source == null) {
            return null;
        }
        
        UserDTO target = new UserDTO();
        
        // 直接调用getter/setter方法
        target.setName(source.getName());
        target.setEmail(source.getEmail());
        target.setId(String.valueOf(source.getId()));
        target.setAge(String.valueOf(source.getAge()));
        
        // 复杂类型转换
        List<String> hobbies = source.getHobbies();
        if (hobbies != null) {
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < hobbies.size(); i++) {
                if (i > 0) json.append(",");
                json.append("\"").append(hobbies.get(i)).append("\"");
            }
            json.append("]");
            target.setHobbies(json.toString());
        }
        
        return target;
    }
    
    /**
     * 直接字段访问转换实现
     */
    private static UserDTO convertDirectFieldAccess(UserModel source) {
        if (source == null) {
            return null;
        }
        
        // 转换为支持直接字段访问的模型
        DirectAccessUserModel directSource = new DirectAccessUserModel(source);
        DirectAccessUserDTO directTarget = new DirectAccessUserDTO();
        
        // 真正的直接字段访问：target.field = source.field
        directTarget.name = directSource.name;
        directTarget.email = directSource.email;
        directTarget.id = String.valueOf(directSource.id);
        directTarget.age = String.valueOf(directSource.age);
        
        // 复杂类型转换
        if (directSource.hobbies != null) {
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < directSource.hobbies.size(); i++) {
                if (i > 0) json.append(",");
                json.append("\"").append(directSource.hobbies.get(i)).append("\"");
            }
            json.append("]");
            directTarget.hobbies = json.toString();
        }
        
        // 转换回标准DTO格式
        UserDTO result = new UserDTO();
        result.setName(directTarget.name);
        result.setEmail(directTarget.email);
        result.setId(directTarget.id);
        result.setAge(directTarget.age);
        result.setHobbies(directTarget.hobbies);
        
        return result;
    }
    
    /**
     * 内存使用对比
     */
    private static void compareMemoryUsage() {
        System.out.println("=== 内存使用对比 ===");
        
        Runtime runtime = Runtime.getRuntime();
        
        // 强制垃圾回收
        System.gc();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long totalMemory = runtime.totalMemory() / 1024 / 1024;
        long freeMemory = runtime.freeMemory() / 1024 / 1024;
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory() / 1024 / 1024;
        
        System.out.println("总内存: " + totalMemory + "MB");
        System.out.println("已用内存: " + usedMemory + "MB");
        System.out.println("空闲内存: " + freeMemory + "MB");
        System.out.println("最大内存: " + maxMemory + "MB");
        System.out.println();
    }
    
    /**
     * 获取当前已使用内存
     */
    private static long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }
}