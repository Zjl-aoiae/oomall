package cn.edu.xmu.oomall.payment.model;

import cn.edu.xmu.javaee.core.model.ErrorNo;

import java.util.HashMap;
import java.util.Map;

public enum PaymentReturnNo implements ErrorNo {

    /**************************************
     *  支付模块
     ************************************/
    CHANNEL_INVALID(102,"%s支付渠道无效"),
    CHANNEL_EXIST(103,"商铺(id=%d)的支付渠道(id=%d)已经存在"),
    REFUND_MORE(104,"退款金额超过支付对象(id=%d)的金额"),
    DIVREFUND_MORE(105,"分账退回金额超过支付对象(id=%d)的支付分账金额"),
    INVOKEAPI_ERROR(106, "调用%s接口失败");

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
