package example;

/**
 * 用户DTO - 纯数据传输对象（支持Lombok）
 * 
 * 使用说明：
 * 1. 添加Lombok注解可以自动生成getter/setter/toString/builder方法
 * 2. 在类上添加 @Data @Builder @NoArgsConstructor @AllArgsConstructor
 * 3. 删除手动编写的getter/setter/toString方法
 */
public class UserDTO {
    
    private String id;          // Integer -> String
    private String name;        // 相同类型
    private String age;         // int -> String
    private String hobbies;     // List<String> -> JSON
    private String email;       // 相同类型
    private String displayName; // 计算字段
    private String status;      // 外部参数
    private String department;  // 外部参数
    
    // ========== 构造函数 ==========
    public UserDTO() {}
    
    // ========== Getter/Setter方法（可用Lombok @Data注解替代） ==========
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }
    
    public String getHobbies() { return hobbies; }
    public void setHobbies(String hobbies) { this.hobbies = hobbies; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    // ========== toString方法（可用Lombok @Data注解替代） ==========
    @Override
    public String toString() {
        return "UserDTO{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", age='" + age + '\'' +
                ", hobbies='" + hobbies + '\'' +
                ", email='" + email + '\'' +
                ", displayName='" + displayName + '\'' +
                ", status='" + status + '\'' +
                ", department='" + department + '\'' +
                '}';
    }
}