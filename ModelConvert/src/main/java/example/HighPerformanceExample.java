package example;

import java.util.*;

/**
 * 高性能转换器使用示例
 * 展示运行时字段缓存的高性能模型转换
 */
public class HighPerformanceExample {
    
    // 使用运行时缓存转换器
    private static final UserModelToUserDTOCachedConverter converter = new UserModelToUserDTOCachedConverter();
    
    public static void main(String[] args) {
        System.out.println("=== 运行时缓存高性能转换示例 ===\n");
        
        // 1. 创建源模型数据
        UserModel user = new UserModel();
        user.setId(1001);
        user.setName("张三");
        user.setAge(25);
        user.setHobbies(Arrays.asList("读书", "游泳", "编程"));
        user.setEmail("zhangsan@example.com");
        
        // 2. 第一次转换 - 会进行字段分析和缓存
        System.out.println("第一次转换（包含缓存初始化）:");
        long startTime = System.currentTimeMillis();
        UserDTO dto = converter.convert(user);
        long firstTime = System.currentTimeMillis() - startTime;
        System.out.println(dto);
        System.out.println("耗时: " + firstTime + "ms");
        System.out.println();
        
        // 3. 第二次转换 - 使用缓存，高性能
        System.out.println("第二次转换（使用缓存）:");
        startTime = System.currentTimeMillis();
        UserDTO dto2 = converter.convert(user);
        long secondTime = System.currentTimeMillis() - startTime;
        System.out.println(dto2);
        System.out.println("耗时: " + secondTime + "ms");
        System.out.println();
        
        // 4. 批量转换测试
        System.out.println("=== 批量转换测试 ===");
        List<UserModel> users = createTestUsers(5);
        List<UserDTO> dtos = new ArrayList<>();
        
        startTime = System.currentTimeMillis();
        for (UserModel u : users) {
            dtos.add(converter.convert(u));
        }
        long batchTime = System.currentTimeMillis() - startTime;
        
        System.out.println("批量转换结果:");
        for (UserDTO d : dtos) {
            System.out.println("  " + d.getName() + " -> ID:" + d.getId());
        }
        System.out.println("批量转换耗时: " + batchTime + "ms");
        System.out.println();
        
        // 5. 性能对比测试
        performanceTest();
        
        // 6. 展示缓存特性
        System.out.println("=== 运行时缓存特性展示 ===");
        System.out.println("✅ 字段自动发现和分类:");
        System.out.println("  直接映射: name, email (String -> String)");
        System.out.println("  类型转换: id, age (Number -> String)");
        System.out.println("  复杂转换: hobbies (List -> JSON)");
        System.out.println();
        System.out.println("⚡ 性能特点:");
        System.out.println("  第一次转换: 包含字段分析开销");
        System.out.println("  后续转换: 直接使用缓存，接近原生性能");
        System.out.println("  内存友好: 全局缓存避免重复分析");
    }
    
    /**
     * 创建测试用户数据
     */
    private static List<UserModel> createTestUsers(int count) {
        List<UserModel> users = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            UserModel user = new UserModel();
            user.setId(1000 + i);
            user.setName("用户" + i);
            user.setAge(20 + i);
            user.setHobbies(Arrays.asList("爱好" + i + "A", "爱好" + i + "B"));
            user.setEmail("user" + i + "@example.com");
            users.add(user);
        }
        return users;
    }
    
    /**
     * 性能测试 - 对比缓存前后的性能差异
     */
    private static void performanceTest() {
        System.out.println("=== 性能测试（运行时缓存） ===");
        
        int testSize = 50000;
        List<UserModel> users = createTestUsers(testSize);
        
        // 预热 - 确保缓存已初始化
        for (int i = 0; i < 100; i++) {
            converter.convert(users.get(0));
        }
        
        // 性能测试
        long startTime = System.currentTimeMillis();
        List<UserDTO> results = new ArrayList<>();
        
        for (UserModel user : users) {
            results.add(converter.convert(user));
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        System.out.println("转换数据量: " + testSize);
        System.out.println("转换耗时: " + duration + "ms");
        System.out.println("转换速度: " + (testSize * 1000L / duration) + " 条/秒");
        System.out.println("结果数量: " + results.size());
        System.out.println();
        
        if (!results.isEmpty()) {
            UserDTO first = results.get(0);
            System.out.println("第一条转换结果: " + first.getName() + " -> ID:" + first.getId());
        }
        System.out.println();
        
        // 内存使用情况
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        System.out.println("当前内存使用: " + (usedMemory / 1024 / 1024) + "MB");
        System.out.println();
    }
}