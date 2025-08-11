package example;

import java.util.*;

/**
 * 支持直接字段访问的用户模型类
 * 字段使用包访问权限，允许同包内直接访问
 */
public class DirectAccessUserModel {
    
    // 包访问权限字段，支持直接访问
    Integer id;
    String name;
    int age;
    List<String> hobbies;
    String email;
    
    // 构造方法
    public DirectAccessUserModel() {}
    
    public DirectAccessUserModel(UserModel source) {
        this.id = source.getId();
        this.name = source.getName();
        this.age = source.getAge();
        this.hobbies = source.getHobbies();
        this.email = source.getEmail();
    }
    
    @Override
    public String toString() {
        return "DirectAccessUserModel{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", hobbies=" + hobbies +
                ", email='" + email + '\'' +
                '}';
    }
}