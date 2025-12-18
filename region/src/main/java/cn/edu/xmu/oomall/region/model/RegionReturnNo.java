//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.region.model;

import cn.edu.xmu.javaee.core.model.ErrorCode;

/**
 * Region module specific error codes.
 */
public enum RegionReturnNo implements ErrorCode {

    REGION_ABANDONE(901, "RegionReturnNo.REGION_ABANDONE"),
    REGION_INVALID(902, "RegionReturnNo.REGION_INVALID");

    private final int errNo;
    private final String message;
    private final int httpStatus;

    RegionReturnNo(int errNo, String message, int httpStatus) {
        this.errNo = errNo;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    RegionReturnNo(int errNo, String message) {
        this(errNo, message, 200);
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
