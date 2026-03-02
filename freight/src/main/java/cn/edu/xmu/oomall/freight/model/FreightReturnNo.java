//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.model;

import cn.edu.xmu.javaee.core.model.ErrorNo;
import java.util.HashMap;
import java.util.Map;

/**
 * Freight模块专用的错误码
 * 用于运费管理相关的业务逻辑错误返回
 */
public enum FreightReturnNo implements ErrorNo {

    FREIGHT_REGIONEXIST(195,"ReturnNo.FREIGHT_REGIONEXIST"),
    FREIGHT_TEMPLATENOTMATCH(196,"ReturnNo.FREIGHT_TEMPLATENOTMATCH"),
    FREIGHT_WAREHOUSEREGION_EXIST(997, "ReturnNo.FREIGHT_WAREHOUSEREGION_EXIST"),
    FREIGHT_WAREHOUSELOGISTIC_EXIST(998, "ReturnNo.FREIGHT_WAREHOUSELOGISTIC_EXIST"),
    FREIGHT_LOGISTIC_EXIST(999, "ReturnNo.FREIGHT_LOGISTIC_EXIST"),;


    private int errNo;
    private String message;
    private int httpStatus = 200;

    private static final Map<Integer, FreightReturnNo> returnNoMap;
    static {
        returnNoMap = new HashMap<>();
        for (FreightReturnNo enum1 : values()) {
            returnNoMap.put(enum1.errNo, enum1);
        }
    }

    FreightReturnNo(int code, String message, int httpStatus ){
        this.errNo = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    FreightReturnNo(int code, String message){
        this.errNo = code;
        this.message = message;
        this.httpStatus = 200;
    }

    public static FreightReturnNo getReturnNoByCode(int code){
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
