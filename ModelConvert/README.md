# 高性能Java对象转换框架

基于运行时字段缓存技术的高性能Java对象转换框架，支持自动字段映射和类型转换。

## 项目概述

本项目实现了一个高性能的Java对象转换框架，通过运行时字段缓存技术实现自动化的对象映射，无需手写重复的转换代码。框架在第一次转换时自动分析源类和目标类的字段结构并缓存，后续转换直接使用缓存，大幅提升开发效率。

## 核心特性

### 🚀 自动字段映射
- 运行时自动发现和匹配同名字段
- 智能分类处理不同类型的字段转换
- 无需手写重复的getter/setter调用代码

### ⚡ 高性能缓存
- 第一次转换时分析字段并全局缓存
- 后续转换直接使用缓存，避免重复分析
- 线程安全的ConcurrentHashMap缓存实现

### 🔧 智能类型转换
- **直接映射**: 相同类型字段自动赋值 (String → String)
- **类型转换**: 基础类型自动转字符串 (Integer → String, int → String)
- **复杂转换**: 复杂对象自动转JSON (List → JSON字符串)

### 💾 内存友好
- 全局缓存避免重复分析相同类组合
- 支持分批处理，内存使用可控
- 懒加载设计，只在需要时初始化

## 技术架构

```
├── core/
│   ├── BaseConverter.java              # 转换器基类
│   └── CachedFieldConverter.java       # 核心缓存转换器
├── example/
│   ├── UserModel.java                  # 示例源模型
│   ├── UserDTO.java                    # 示例目标模型
│   ├── UserModelToUserDTOCachedConverter.java  # 具体转换器实现
│   ├── HighPerformanceExample.java     # 基础使用示例
│   └── PerformanceComparisonTest.java  # 性能对比测试
├── 性能测试报告.md                      # 详细性能分析报告
└── 代码结构说明.md                      # 代码架构说明
```

## 快速开始

### 1. 定义模型类

```java
// 源模型
public class UserModel {
    private Integer id;
    private String name;
    private int age;
    private List<String> hobbies;
    private String email;
    // getter/setter方法...
}

// 目标模型
public class UserDTO {
    private String id;      // Integer → String 自动转换
    private String name;    // String → String 直接映射
    private String age;     // int → String 自动转换
    private String hobbies; // List → JSON 复杂转换
    private String email;   // String → String 直接映射
    // getter/setter方法...
}
```

### 2. 创建转换器

```java
public class UserModelToUserDTOCachedConverter extends CachedFieldConverter<UserModel, UserDTO> {
    public UserModelToUserDTOCachedConverter() {
        super(UserModel.class, UserDTO.class);
    }
}
```

### 3. 使用转换器

```java
// 创建转换器实例
UserModelToUserDTOCachedConverter converter = new UserModelToUserDTOCachedConverter();

// 单个对象转换
UserModel user = new UserModel();
// ... 设置用户数据
UserDTO dto = converter.convert(user);

// 批量转换
List<UserModel> users = Arrays.asList(user1, user2, user3);
List<UserDTO> dtos = converter.convertList(users);
```

## 性能表现

基于100万条数据的性能测试结果：

| 转换方案 | 转换速度 | 内存使用 | 特点 |
|---------|---------|---------|------|
| **运行时缓存转换器** | 956,022条/秒 | 230MB | 完全自动化，无需手写代码 |
| **直接getter/setter** | 2,688,172条/秒 | 30MB | 手写代码，性能最优 |
| **直接字段访问** | 3,921,568条/秒 | 189MB | 破坏封装性，极致性能 |

### 性能优化建议

**大数据量处理**：建议使用分批处理模式
```java
// 分批处理示例 (1000条一批)
for (int batch = 0; batch < totalBatches; batch++) {
    List<UserModel> batchData = getBatchData(batch, 1000);
    List<UserDTO> batchResults = converter.convertList(batchData);
    
    // 处理结果 (如写入文件)
    processBatchResults(batchResults);
    
    // 释放内存
    batchResults = null;
}
```

分批处理可将内存使用降低99.9%，从230MB降至约0.23MB。

## 技术栈

- **JDK 24** - 使用最新Java特性
- **Maven** - 项目构建管理
- **Jackson** - JSON序列化支持
- **反射API** - 运行时字段分析
- **ConcurrentHashMap** - 线程安全缓存

## 适用场景

### ✅ 推荐使用
- 需要大量对象转换的业务场景
- 希望减少重复代码编写的项目
- 对开发效率要求较高的快速开发
- 字段映射关系相对稳定的系统

### ⚠️ 谨慎使用
- 对性能要求极致的核心模块 (建议直接getter/setter)
- 字段映射关系频繁变化的场景
- 内存资源极度受限的环境

## 编译和运行

```bash
# 编译项目
javac -cp "jackson-databind.jar;jackson-core.jar;jackson-annotations.jar" -d target/classes src/main/java/core/*.java src/main/java/example/*.java

# 运行基础示例
java -cp "target/classes;jackson-*.jar" example.HighPerformanceExample

# 运行性能对比测试
java -Xmx2g -cp "target/classes;jackson-*.jar" example.PerformanceComparisonTest
```

## 扩展开发

### 自定义转换器

```java
public class CustomConverter extends CachedFieldConverter<SourceClass, TargetClass> {
    public CustomConverter() {
        super(SourceClass.class, TargetClass.class);
    }
    
    // 可以重写convert方法添加自定义逻辑
    @Override
    public TargetClass convert(SourceClass source) {
        TargetClass result = super.convert(source);
        // 添加自定义处理逻辑
        return result;
    }
}
```

### 添加新的类型转换支持

在`CachedFieldConverter`中扩展`isSimpleConversion`和转换逻辑：

```java
private boolean isSimpleConversion(Field sourceField, Field targetField) {
    // 添加新的类型转换判断逻辑
    // 例如：Date → String, BigDecimal → String 等
}
```

## 贡献指南

1. Fork 本项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 更新日志

### v1.0.0 (2025-08-11)
- ✨ 实现运行时字段缓存转换器
- ✨ 支持自动字段映射和类型转换
- ✨ 添加性能对比测试和详细报告
- 📝 完善文档和使用示例

---

**注意**: 本框架专注于高性能和自动化，在性能和开发效率之间提供了良好的平衡。对于性能要求极致的场景，建议结合直接getter/setter方案使用。