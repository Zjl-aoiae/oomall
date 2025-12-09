//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.model;

import java.util.HashMap;
import java.util.Map;

/**
 * 各模块公用的错误码
 * @author Ming Qiu
 */
public enum ReturnNo {

    OK(0,"ReturnNo.OK"),
    CREATED(1, "ReturnNo.CREATED", 201),
    INTERNAL_SERVER_ERR(2, "ReturnNo.INTERNAL_SERVER_ERR",500),
    FIELD_NOTVALID(3, "ReturnNo.FIELD_NOTVALID",400),
    RESOURCE_ID_NOTEXIST(4, "ReturnNo.RESOURCE_ID_NOTEXIST",404),
    STATENOTALLOW(7,"ReturnNo.STATENOTALLOW"),
    RESOURCE_ID_OUTSCOPE(17, "ReturnNo.RESOURCE_ID_OUTSCOPE",403),
    CREATEOBJ_NOTEXIST(18, "ReturnNo.CREATEOBJ_NOTEXIST"),
    SAMEOBJECT(19, "ReturnNo.SAMEOBJECT"),
    APPLICATION_PARAM_ERR(24, "ReturnNo.APPLICATION_PARAM_ERR",500),
    UPLOAD_FILE_FAILED(28, "ReturnNo.UPLOAD_FILE_FAILED"),
    GET_FILE_FAILED(29, "ReturnNo.GET_FILE_FAILED"),
    DEL_FILE_FAILED(30, "ReturnNo.DEL_FILE_FAILED"),
    EXISTED_RELATION(31, "ReturnNo.EXISTED_RELATION"),
    INCONSISTENT_DATA(5, "ReturnNo.INCONSISTENT_DATA"),

    /**************************************
     * 权限/认证模块
     ************************************/
    AUTH_NEED_LOGIN(501, "ReturnNo.AUTH_NEED_LOGIN", 401),
    AUTH_INVALID_JWT(502, "ReturnNo.AUTH_INVALID_JWT", 401),
    AUTH_NO_RIGHT(503, "ReturnNo.AUTH_NO_RIGHT", 403),

    /**************************************
     * 支付模块
     ************************************/
    PAY_CHANNEL_INVALID(102, "ReturnNo.PAY_CHANNEL_INVALID"),
    PAY_CHANNEL_EXIST(103, "ReturnNo.PAY_CHANNEL_EXIST"),
    PAY_REFUND_MORE(104, "ReturnNo.PAY_REFUND_MORE"),
    PAY_DIVREFUND_MORE(105, "ReturnNo.PAY_DIVREFUND_MORE"),
    PAY_INVOKEAPI_ERROR(106, "ReturnNo.PAY_INVOKEAPI_ERROR"),

    /***************************************************
     * 商铺模块错误码
     **************************************************/
    SHOP_USER_HASSHOP(199, "ReturnNo.SHOP_USER_HASSHOP"),
    FREIGHT_REGION_NOTREACH(198, "ReturnNo.FREIGHT_REGION_NOTREACH"),
    FREIGHT_REGIONOBSOLETE(197, "ReturnNo.FREIGHT_REGIONOBSOLETE"),
    FREIGHT_TEMPLATENOTMATCH(196, "ReturnNo.FREIGHT_TEMPLATENOTMATCH"),
    FREIGHT_REGIONEXIST(195, "ReturnNo.FREIGHT_REGIONEXIST"),

    /***************************************************
     * 商品模块错误码
     **************************************************/
    CATEGORY_NOTPERMIT(201, "ReturnNo.CATEGORY_NOTPERMIT"),
    CATEGORY_SAME(202, "ReturnNo.CATEGORY_SAME"),
    CATEGORY_NOTALLOW(203, "ReturnNo.CATEGORY_NOTALLOW"),

    SHARE_UNSHARABLE(214, "ReturnNo.SHARE_UNSHARABLE"),
    ADVSALE_NOTCOEXIST(215, "ReturnNo.ADVSALE_NOTCOEXIST"),
    GROUPON_NOTCOEXIST(216, "ReturnNo.GROUPON_NOTCOEXIST"),

    GOODS_STOCK_SHORTAGE(296, "ReturnNo.GOODS_STOCK_SHORTAGE"),
    GOODS_ONSALE_NOTEFFECTIVE(297, "ReturnNo.GOODS_ONSALE_NOTEFFECTIVE"),
    GOODS_ONSALE_CONFLICT(299, "ReturnNo.GOODS_ONSALE_CONFLICT"),

    LATE_BEGINTIME(19, "ReturnNo.LATE_BEGINTIME"),
    ADV_SALE_TIMELATE(220, "ReturnNo.ADV_SALE_TIMELATE"),
    ADV_SALE_TIMEEARLY(221, "ReturnNo.ADV_SALE_TIMEEARLY"),
    COUPON_TIMELATE(217, "ReturnNo.COUPON_TIMELATE"),

    /***************************************************
     * 顾客模块错误码
     **************************************************/
    ADDRESS_OUTLIMIT(601, "ReturnNo.ADDRESS_OUTLIMIT"),

    ORDERITEM_NOTSHARED(606, "ReturnNo.ORDERITEM_NOTSHARED"),
    CUSTOMERID_NOTEXIST(608, "ReturnNo.CUSTOMERID_NOTEXIST"),
    CUSTOMER_INVALID_ACCOUNT(609, "ReturnNo.CUSTOMER_INVALID_ACCOUNT"),
    CUSTOMER_FORBIDDEN(610, "ReturnNo.CUSTOMER_FORBIDDEN"),
    CUSTOMER_NAMEEXIST(611, "ReturnNo.CUSTOMER_NAMEEXIST"),
    CUSTOMER_PASSWORDSAME(612, "ReturnNo.CUSTOMER_PASSWORDSAME"),
    CUSTOMER_MOBILEEXIST(613, "ReturnNo.CUSTOMER_MOBILEEXIST"),
    CUSTOMER_MOBILEDIFF(614, "ReturnNo.CUSTOMER_MOBILEDIFF"),
    CUSTOMER_CARTNOTALLOW(615, "ReturnNo.CUSTOMER_CARTNOTALLOW"),

    COUPON_NOTBEGIN(696, "ReturnNo.COUPON_NOTBEGIN"),
    COUPON_FINISH(697, "ReturnNo.COUPON_FINISH"),
    COUPON_END(698, "ReturnNo.COUPON_END"),
    COUPON_EXIST(699, "ReturnNo.COUPON_EXIST"),

    /**************************************
     * 售后模块
     ************************************/
    ARBITRATION_NOTSELF(701, "ReturnNo.ARBITRATION_NOTSELF"),
    ARBITRATION_NOT_APPLICANT(702, "ReturnNo.ARBITRATION_NOT_APPLICANT"),
    AFTERSALE_NOT_RETURNCHANGE(703, "ReturnNo.AFTERSALE_NOT_RETURNCHANGE"),
    AFTERSALE_NOT_SELFSENDBACK(704, "ReturnNo.AFTERSALE_NOT_SELFSENDBACK"),
    AFTERSALE_INARBITRATION(705, "ReturnNo.AFTERSALE_INARBITRATION"),

    /***************************************************
     * 订单模块错误码
     **************************************************/
    ORDER_CHANGENOTALLOW(801, "ReturnNo.ORDER_CHANGENOTALLOW"),
    ITEM_OVERMAXQUANTITY(802, "ReturnNo.ITEM_OVERMAXQUANTITY"),

    /**************************************
     * 地区模块
     ************************************/
    REGION_ABANDONE(901, "ReturnNo.REGION_ABANDONE"),
    REGION_INVALID(902, "ReturnNo.REGION_INVALID"),

    /**************************************
     * 物流模块
     ************************************/
    FREIGHT_WAREHOUSEREGION_EXIST(997, "ReturnNo.FREIGHT_WAREHOUSEREGION_EXIST"),
    FREIGHT_WAREHOUSELOGISTIC_EXIST(998, "ReturnNo.FREIGHT_WAREHOUSELOGISTIC_EXIST"),
    FREIGHT_LOGISTIC_EXIST(999, "ReturnNo.FREIGHT_LOGISTIC_EXIST");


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

    ReturnNo(int code, String message, int httpStatus ){
        this.errNo = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    ReturnNo(int code, String message){
        this.errNo = code;
        this.message = message;
        this.httpStatus = 200;
    }

    public static ReturnNo getReturnNoByCode(int code){
        return returnNoMap.get(code);
    }

    public int getErrNo() {
        return errNo;
    }

    public String getMessage(){
        return message;
    }

    public int getHttpStatus() {return httpStatus;}
}