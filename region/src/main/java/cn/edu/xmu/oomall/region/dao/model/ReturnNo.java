package cn.edu.xmu.oomall.region.dao.model;

import cn.edu.xmu.javaee.core.model.ErrorCode;

import java.util.HashMap;
import java.util.Map;

/**
 * 地区模块专用的错误码
 */
public enum ReturnNo implements ErrorCode {

    REGION_ABANDONE(901, "ReturnNo.REGION_ABANDONE"),
    REGION_INVALID(902, "ReturnNo.REGION_INVALID");

    private int errNo;
    private String message;
    private int httpStatus = 200;

    private static final Map<Integer, ReturnNo> returnNoMap;

    static {
        returnNoMap = new HashMap<>();
        for (ReturnNo enum1 : values()) {
            returnNoMap.put(enum1.errNo, enum1);
        }
    }

    ReturnNo(int code, String message, int httpStatus) {
        this.errNo = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    ReturnNo(int code, String message) {
        this.errNo = code;
        this.message = message;
        this.httpStatus = 200;
    }

    public static ReturnNo getReturnNoByCode(int code) {
        return returnNoMap.get(code);
    }

    @Override
    public int getErrNo() {
        return errNo;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public int getHttpStatus() {
        return httpStatus;
    }
}
