package cn.edu.xmu.oomall.payment.model;

import cn.edu.xmu.javaee.core.model.ErrorNo;

import java.util.HashMap;
import java.util.Map;

public enum PaymentReturnNo implements ErrorNo {

    /**************************************
     *  支付模块
     ************************************/
    CHANNEL_INVALID(102,"ReturnNo.CHANNEL_INVALID"),
    CHANNEL_EXIST(103,"ReturnNo.CHANNEL_EXIST"),
    REFUND_MORE(104,"ReturnNo.REFUND_MORE"),
    DIVREFUND_MORE(105,"ReturnNo.DIVREFUND_MORE"),
    INVOKEAPI_ERROR(106, "ReturnNo.INVOKEAPI_ERROR");

    private int errNo;
    private String message;
    private int httpStatus = 200;

    private static final Map<Integer, PaymentReturnNo> returnNoMap;
    static {
        returnNoMap = new HashMap<>();
        for (PaymentReturnNo enum1 : values()) {
            returnNoMap.put(enum1.errNo, enum1);
        }
    }

    PaymentReturnNo(int code, String message, int httpStatus ){
        this.errNo = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    PaymentReturnNo(int code, String message){
        this.errNo = code;
        this.message = message;
        this.httpStatus = 200;
    }

    public static PaymentReturnNo getReturnNoByCode(int code){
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
