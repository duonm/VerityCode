package example;

import core.CachedFieldConverter;

/**
 * UserModel到UserDTO的缓存转换器
 * 使用运行时字段缓存技术，第一次转换后性能接近直接字段访问
 */
public class UserModelToUserDTOCachedConverter extends CachedFieldConverter<UserModel, UserDTO> {
    
    public UserModelToUserDTOCachedConverter() {
        super(UserModel.class, UserDTO.class);
    }
    
    /**
     * 创建转换器实例的工厂方法
     */
    public static UserModelToUserDTOCachedConverter create() {
        return new UserModelToUserDTOCachedConverter();
    }
}