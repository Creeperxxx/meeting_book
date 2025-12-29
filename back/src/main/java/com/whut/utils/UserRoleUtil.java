package com.whut.utils;

import com.whut.mapper.UserMapper;
import com.whut.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 用户角色工具类
 */
@Component
public class UserRoleUtil {
    
    private static UserMapper userMapper;
    
    @Autowired
    public void setUserMapper(UserMapper userMapper) {
        UserRoleUtil.userMapper = userMapper;
    }
    
    /**
     * 获取当前登录用户信息
     */
    public static User getCurrentUser() {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        if (userId == null) {
            return null;
        }
        // 从数据库查询用户信息（包含角色）
        return userMapper.findById(userId);
    }
    
    /**
     * 判断当前用户是否是管理员
     */
    public static boolean isAdmin() {
        User user = getCurrentUser();
        return user != null && "ADMIN".equals(user.getUserRole());
    }
    
    /**
     * 获取当前用户ID
     */
    public static Integer getCurrentUserId() {
        Map<String, Object> map = ThreadLocalUtil.get();
        return (Integer) map.get("id");
    }
}

