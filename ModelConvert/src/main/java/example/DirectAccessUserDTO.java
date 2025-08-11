package example;

/**
 * 支持直接字段访问的用户DTO类
 * 字段使用包访问权限，允许同包内直接访问
 */
public class DirectAccessUserDTO {
    
    // 包访问权限字段，支持直接访问
    String id;
    String name;
    String age;
    String hobbies;
    String email;
    String displayName;
    String status;
    String department;
    
    // 构造方法
    public DirectAccessUserDTO() {}
    
    @Override
    public String toString() {
        return "DirectAccessUserDTO{" +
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
    
    // 为了测试需要，提供getter方法
    public String getName() { return name; }
    public String getId() { return id; }
}