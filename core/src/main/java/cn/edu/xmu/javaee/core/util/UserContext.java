package cn.edu.xmu.javaee.core.util;

import cn.edu.xmu.javaee.core.model.UserToken;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

public class UserContext {

    private static final ThreadLocal<UserToken> userTokenThreadLocal= new ThreadLocal<>();

    public static void setLoginUser(UserToken user){
        userTokenThreadLocal.set(user);
    }

    public static UserToken getLoginUser(){
        return userTokenThreadLocal.get();
    }
}
