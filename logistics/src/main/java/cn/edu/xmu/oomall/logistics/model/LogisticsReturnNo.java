//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.logistics.model;

import cn.edu.xmu.javaee.core.model.ErrorNo;
import java.util.HashMap;
import java.util.Map;

/**
 * Logistics模块专用的错误码
 * 用于物流管理相关的业务逻辑错误返回
 */
public enum LogisticsReturnNo implements ErrorNo {

    Express_Not_Belong_To_Shop(501, "ReturnNo.Express_Not_Belong_To_Shop"),
    Express_Status_Not_Allowed(502, "ReturnNo.Express_Status_Not_Allowed"),
    Shop_No_Available_Warehouse(503, "ReturnNo.Shop_No_Available_Warehouse");

    private int errNo;
    private String message;
    private int httpStatus = 200;

    private static final Map<Integer, LogisticsReturnNo> returnNoMap;
    static {
        returnNoMap = new HashMap<>();
        for (LogisticsReturnNo enum1 : values()) {
            returnNoMap.put(enum1.errNo, enum1);
        }
    }

    LogisticsReturnNo(int code, String message, int httpStatus) {
        this.errNo = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    LogisticsReturnNo(int code, String message) {
        this.errNo = code;
        this.message = message;
        this.httpStatus = 200;
    }

    public static LogisticsReturnNo getReturnNoByCode(int code) {
        return returnNoMap.get(code);
    }

    public int getErrNo() {
        return errNo;
    }

    public String getMessage() {
        return message;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
