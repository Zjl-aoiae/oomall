package cn.edu.xmu.javaee.core.util;

import cn.edu.xmu.javaee.core.model.UserToken;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.Objects;

public class UserContext {

    private static final ThreadLocal<UserToken> userTokenThreadLocal= new ThreadLocal<>();

    public static void setLoginUser(UserToken user){
        userTokenThreadLocal.set(user);
    }

    public static UserToken getLoginUser(){
        UserToken user = userTokenThreadLocal.get();
        return Objects.nonNull(user) ? user : UserToken.builder().
                id(null).name(null).departId(null).userLevel(null).expireTime(null).build();
    }
}
