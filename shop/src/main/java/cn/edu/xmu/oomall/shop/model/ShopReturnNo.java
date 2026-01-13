//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.model;

import cn.edu.xmu.javaee.core.model.ErrorNo;
import java.util.HashMap;
import java.util.Map;

/**
 * Shop模块专用的错误码
 * 用于商铺管理相关的业务逻辑错误返回
 */
public enum ShopReturnNo implements ErrorNo {

    SHOP_USER_HASSHOP(901, "ReturnNo.SHOP_USER_HASSHOP"),
    SHOP_STATENOTALLOW(902, "ReturnNo.SHOP_STATENOTALLOW");


    private int errNo;
    private String message;
    private int httpStatus = 200;

    private static final Map<Integer, ShopReturnNo> returnNoMap;
    static {
        returnNoMap = new HashMap<>();
        for (ShopReturnNo enum1 : values()) {
            returnNoMap.put(enum1.errNo, enum1);
        }
    }

    ShopReturnNo(int code, String message, int httpStatus ){
        this.errNo = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    ShopReturnNo(int code, String message){
        this.errNo = code;
        this.message = message;
        this.httpStatus = 200;
    }

    public static ShopReturnNo getReturnNoByCode(int code){
        return returnNoMap.get(code);
    }

    public int getErrNo() {
        return errNo;
    }

    public String getMessage(){
        return message;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}