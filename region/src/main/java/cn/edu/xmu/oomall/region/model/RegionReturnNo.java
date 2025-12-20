//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.region.model;

import cn.edu.xmu.javaee.core.model.ErrorNo;
import java.util.HashMap;
import java.util.Map;

/**
 * Region模块专用的错误码
 * 用于地区管理相关的业务逻辑错误返回
 */
public enum RegionReturnNo implements ErrorNo {

    REGION_ABANDONE(901, "ReturnNo.REGION_ABANDONE"),
    REGION_INVALID(902, "ReturnNo.REGION_INVALID");


    private int errNo;
    private String message;
    private int httpStatus = 200;

    private static final Map<Integer, RegionReturnNo> returnNoMap;
    static {
        returnNoMap = new HashMap<>();
        for (RegionReturnNo enum1 : values()) {
            returnNoMap.put(enum1.errNo, enum1);
        }
    }

    RegionReturnNo(int code, String message, int httpStatus ){
        this.errNo = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    RegionReturnNo(int code, String message){
        this.errNo = code;
        this.message = message;
        this.httpStatus = 200;
    }

    public static RegionReturnNo getReturnNoByCode(int code){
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
