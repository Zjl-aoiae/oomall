package cn.edu.xmu.oomall.region.exception;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.oomall.region.model.RegionReturnNo;

public class RegionBusinessException extends BusinessException {

    private final RegionReturnNo regionReturnNo;

    public RegionBusinessException(RegionReturnNo regionReturnNo, Object... args) {
        super(regionReturnNo.getErrNo(), regionReturnNo.getMessage(), args);
        this.regionReturnNo = regionReturnNo;
    }

    public RegionReturnNo getRegionReturnNo() {
        return regionReturnNo;
    }
}